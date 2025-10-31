package net.ethandankiw.nodes.server;

import java.security.PublicKey;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.crypto.KeyManager;
import net.ethandankiw.core.messaging.MessageHandler;
import net.ethandankiw.core.messaging.MessageSecurity;
import net.ethandankiw.data.enums.ExitCodes;
import net.ethandankiw.data.messages.handshake.NetworkConfigMessage;
import net.ethandankiw.data.records.client.ClientConnection;
import net.ethandankiw.data.records.client.ClientNetworkConfig;
import net.ethandankiw.data.records.connection.ConnectionInfo;
import net.ethandankiw.nodes.server.manager.ServerConfigManager;
import net.ethandankiw.nodes.server.store.ServerRegistryStore;
import net.ethandankiw.nodes.server.threads.ServerHeartbeatThread;
import net.ethandankiw.nodes.server.threads.ServerRegisterThread;
import net.ethandankiw.nodes.server.threads.ServerThreadManager;

@SuppressWarnings({ "java:S2095", "java:S2583" })
public class NameServer {

	// Store the server config manager
	public static final @NotNull ServerConfigManager configManager = new ServerConfigManager();

	// Store the server thread manager
	public static final @NotNull ServerThreadManager threadManager = new ServerThreadManager();

	// Simple SLF4J Logger
	private static final Logger logger = LoggerFactory.getLogger(NameServer.class);

	// Maps a connected client's UUID to the static ConnectionInfo (host/port) allocated to it.
	private static final @NotNull Map<UUID, ConnectionInfo> assignmentConnection = new HashMap<>();

	// Tracks the pool of static ConnectionInfo objects that are currently free and assigned.
	private static final @NotNull List<ConnectionInfo> availableSlots = new ArrayList<>();
	private static final @NotNull List<ConnectionInfo> assignedSlots = new ArrayList<>();


	public static void main(String[] args) {
		// Log that keys are being generated
		logger.trace("Generating RSA keys...");

		// Generate RSA keys
		boolean generated = KeyManager.generateKeys();

		// If the keys could not be generated
		if (!generated) {
			logger.error("Unable to generate RSA keys for the NameServer");
			System.exit(ExitCodes.FAILED_INITIALISATION.ordinal());
		}

		// Get the network config
		List<ConnectionInfo> networkInfo = configManager.getNetworkConnectionInfo();

		// Store the network config info
		availableSlots.addAll(networkInfo);
		logger.debug("Initialised {} network slots", networkInfo.size());

		// Log that the heartbeat thread is starting
		logger.debug("[{}] Starting client heartbeat thread...", configManager.getName());

		// Start the client heartbeat thread
		boolean heartbeatThread = ServerHeartbeatThread.start();

		// If the server heartbeat thread has not been started
		if (!heartbeatThread) {
			logger.error("Unable to start the client heartbeat thread");
			System.exit(ExitCodes.FAILED_THREAD_INITIALISATION.ordinal());
		}

		// Log that the heartbeat thread has started
		logger.info("[{}] Client heartbeat thread has started", configManager.getName());

		// Log that the registration thread is starting
		logger.debug("[{}] Starting client registration thread...", configManager.getName());

		// Start the client registration thread
		boolean registrationThread = ServerRegisterThread.start();

		// If the server register thread has not been started
		if (!registrationThread) {
			logger.error("Unable to start the client registration thread");
			System.exit(ExitCodes.FAILED_THREAD_INITIALISATION.ordinal());
		}

		// Log that the heartbeat thread has started
		logger.info("[{}] Client registration thread has started", configManager.getName());

		// Automatically shutdown the thread manager when it has no active tasks
		threadManager.autoShutdownOnTaskCompletion();

		// Wait for all clients to be registered
		ServerRegisterThread.awaitAllClientRegistrations();
	}


	public static void distributeNetworkConfig() {
		// Get the list of clients from the registry
		List<ClientConnection> clientConnections = ServerRegistryStore.getClients();

		// Create a list of client network configs
		List<ClientNetworkConfig> networkConfigs = new ArrayList<>();

		// Rebuild the network configuration list by iterating over the connected clients
		// and looking up their assigned host/port from the assignmentConnections map
		for (ClientConnection client : clientConnections) {
			// Get the UUID of the client
			UUID uuid = client.uuid();

			// Get the connection info for the UUID
			ConnectionInfo connection = assignmentConnection.get(uuid);

			// If the connection info does not exist
			if (connection == null) {
				logger.error("Unable to find connection info for {}", uuid);
				continue;
			}

			// Get the name and public key for the client
			String name = client.name();
			PublicKey key = client.publicKey();

			// Get the connection info for this client
			String host = connection.host();
			Integer port = connection.port();

			// Add the new client config to the list of network configs
			networkConfigs.add(new ClientNetworkConfig(uuid, name, host, port, key));
		}

		// Get the UUID of the server
		UUID sender = configManager.getServerUuid();

		// Stringify the list of configs
		String configString = ClientNetworkConfig.stringifyList(networkConfigs);

		// For each of the connected clients
		for (ClientConnection client : clientConnections) {
			// Get the UUID of the receiver
			UUID receiver = client.uuid();

			// Create a new network config message
			NetworkConfigMessage message = new NetworkConfigMessage(sender, receiver);

			// Set the config string (full network topology) in the payload
			message.setConfig(configString);

			// Encrypt the message payload using the specific client's public key
			boolean encrypted = MessageSecurity.encryptPayload(message, client.publicKey());

			// If the message could not be encrypted
			if (!encrypted) {
				logger.warn("Unable to encrypt payload for network config for client {}", client.uuid());
				continue;
			}

			// Send the message to the client using its specific socket
			boolean sent = MessageHandler.sendMessage(message, client.socket());

			// If the message was not sent
			if (!sent) {
				logger.error("Unable to send the network config message to client: {} ({})", client.name(), client.uuid());
			} else {
				logger.info("Sent network config to client: {} ({})", client.name(), client.uuid());
			}
		}
	}


	/**
	 * Finds and assigns a unique, available ConnectionInfo slot to a newly registered client UUID.
	 * Called by the registration handler.
	 *
	 * @param clientUuid The UUID of the client that just registered.
	 * @return The assigned ConnectionInfo, or null if all slots are full.
	 */
	public static @Nullable ConnectionInfo allocateConnectionInfo(@NotNull UUID clientUuid) {
		// Lock to ensure thread safety during slot allocation (since ServerRegisterThread uses a ThreadPool)
		synchronized (assignmentConnection) {
			if (availableSlots.isEmpty()) {
				logger.error("Cannot allocate ConnectionInfo: All static network slots are currently assigned.");
				return null;
			}

			// Get the first available slot and remove it from the available list
			ConnectionInfo assignedInfo = availableSlots.removeFirst();

			// Move the slot to the assigned list
			assignedSlots.add(assignedInfo);

			// Map the client's dynamic UUID to the static ConnectionInfo
			assignmentConnection.put(clientUuid, assignedInfo);

			logger.info("Allocated unique network slot {}:{} to client {}", assignedInfo.host(), assignedInfo.port(), clientUuid);
			return assignedInfo;
		}
	}


	/**
	 * Deallocates a ConnectionInfo slot when a client disconnects.
	 * This makes the host/port available for a new connecting client.
	 * Called by the heartbeat thread.
	 *
	 * @param clientUuid The UUID of the client that disconnected.
	 * @return true if deallocation was successful, false otherwise.
	 */
	public static boolean deallocateConnectionInfo(@NotNull UUID clientUuid) {
		// Lock to ensure thread safety during slot deallocation
		synchronized (assignmentConnection) {
			ConnectionInfo deallocatedInfo = assignmentConnection.remove(clientUuid);

			if (deallocatedInfo == null) {
				logger.warn("Attempted to deallocate slot for unknown client UUID: {}", clientUuid);
				return false;
			}

			// Move the slot from the assigned list back to the available list
			assignedSlots.remove(deallocatedInfo);
			availableSlots.add(deallocatedInfo);

			logger.warn("Deallocated network slot {}:{} for client {}", deallocatedInfo.host(), deallocatedInfo.port(), clientUuid);
			return true;
		}
	}
}