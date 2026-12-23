package net.ethandankiw.nodes.server.threads;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.records.client.ClientConnection;
import net.ethandankiw.data.threads.SchedulerPool;
import net.ethandankiw.nodes.server.NameServer;
import net.ethandankiw.nodes.server.service.ServerHeartbeatHandler;
import net.ethandankiw.nodes.server.store.ServerRegistryStore;

public class ServerHeartbeatThread {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(ServerHeartbeatThread.class);

	// Flag to indicate if the heartbeat thread is running
	private static final @NotNull AtomicBoolean running = new AtomicBoolean(false);

	// Store the expected number of successful client registrations
	private static final @NotNull Integer EXPECTED_REGISTRATIONS = NameServer.configManager.getNetworkSize();

	// Thread pool for handling individual client registration connections
	private static @Nullable SchedulerPool heartbeatScheduler;


	/**
	 * Private Constructor
	 */
	private ServerHeartbeatThread() {
	}


	/**
	 * Helper method for getting the simple name of the thread
	 */
	public static @NotNull String getName() {
		return ServerRegisterThread.class.getSimpleName();
	}


	/**
	 * Start the heartbeat thread to check the health of connected clients
	 */
	public static boolean start() {
		// If the registration thread is already running
		if (heartbeatScheduler != null) {
			logger.warn("Heartbeat thread is already running");
			return false;
		}

		// Create the required thread pool
		heartbeatScheduler = new SchedulerPool(getName(), EXPECTED_REGISTRATIONS * 2);

		// Start the scheduled heartbeat that will periodically check the health of connected clients
		return NameServer.threadManager.executeTask(ServerHeartbeatThread::startHeartbeatScheduler);
	}


	private static void startHeartbeatScheduler() {
		assert heartbeatScheduler != null;

		// Submit a scheduled event that polls for client health and checks registry status
		heartbeatScheduler.schedule(() -> {
			// List to temporarily hold clients that are found to be dead
			ArrayList<ClientConnection> deadClients = new ArrayList<>();

			// Get the list of connected clients from the registry (safe copy)
			List<ClientConnection> registry = ServerRegistryStore.getClients();

			// For each of the clients
			for (ClientConnection client : registry) {
				// Perform a heartbeat check
				boolean alive = ServerHeartbeatHandler.performHeartbeat(client);

				// If the client is dead
				if (!alive) {
					// Log that the client is dead
					logger.error("Client {} ({}) is dead", client.name(), client.uuid());
					deadClients.add(client);
					continue;
				}

				logger.trace("Client {} ({}) is alive", client.name(), client.uuid());
			}

			// --- Handle Dropped Clients ---
			if (!deadClients.isEmpty()) {
				// Indicate that a client slot should be re-registered for each dropped client
				for (ClientConnection client : deadClients) {
					ServerRegisterThread.unregisterClient(client);
				}

				// Remove all dead clients from the registry. This also sets the 'isDirty' flag.
				ServerRegistryStore.removeClients(deadClients);

				logger.info("Removed {} dead clients from the registry.", deadClients.size());
			}

			//			// If required number of clients have not registered
			//			if (!ServerRegisterThread.allClientsRegistered()) {
			//				return;
			//			}

			// --- Configuration Update Check ---
			// Check if the registry has been modified (a client was removed or added).
			if (ServerRegistryStore.isDirty()) {
				logger.info("Registry change detected. Distributing updated network config.");
				// Call the NameServer helper to distribute the new configuration
				NameServer.distributeNetworkConfig();
			}

		}, 5, TimeUnit.SECONDS);
	}


	/**
	 * Stop the heartbeat thread by shutting down its schedulers.
	 *
	 * @return true if both schedulers were successfully shut down, false otherwise.
	 */
	public static boolean stop() {
		// If the heartbeat thread is not running
		if (heartbeatScheduler == null) {
			logger.warn("Heartbeat thread is not running");
			return false;
		}

		// Shutdown the heartbeat thread
		boolean success = heartbeatScheduler.shutdown();
		heartbeatScheduler = null;

		// Reset running flag
		running.set(false);

		return success;
	}
}
