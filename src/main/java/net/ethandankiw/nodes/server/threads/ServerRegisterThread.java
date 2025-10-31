package net.ethandankiw.nodes.server.threads;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicBoolean;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.socket.ClientSocketUtils;
import net.ethandankiw.core.socket.ServerSocketUtils;
import net.ethandankiw.data.records.client.ClientConnection;
import net.ethandankiw.data.threads.BidirectionalLatch;
import net.ethandankiw.data.threads.ThreadPool;
import net.ethandankiw.nodes.server.NameServer;
import net.ethandankiw.nodes.server.manager.ServerSocketManager;
import net.ethandankiw.nodes.server.service.ServerHeartbeatHandler;
import net.ethandankiw.nodes.server.service.ServerRegistrationHandler;

public class ServerRegisterThread {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(ServerRegisterThread.class);

	// Store the expected number of successful client registrations
	private static final @NotNull Integer EXPECTED_REGISTRATIONS = NameServer.configManager.getNetworkSize();

	// Store the state of the registration thread
	private static final @NotNull AtomicBoolean acceptingConnections = new AtomicBoolean(false);

	// Semaphore to limit simultaneous registration attempts to the expected client count
	private static @NotNull Semaphore attemptedRegistrations = new Semaphore(EXPECTED_REGISTRATIONS);

	// Latch to wait for registration completion
	private static final @NotNull CountDownLatch completionLatch = new CountDownLatch(1);

	// Latch to wait until all clients have registered
	private static @NotNull BidirectionalLatch requiredRegistrations = new BidirectionalLatch(EXPECTED_REGISTRATIONS);

	// Store the server socket that is listening for registration connections
	private static @Nullable ServerSocket registrationServer;

	// Thread pool for handling individual client registration connections
	private static @Nullable ThreadPool pool;


	/**
	 * Private Constructor
	 */
	private ServerRegisterThread() {
	}


	/**
	 * Helper method for getting the simple name of the thread
	 */
	public static @NotNull String getName() {
		return ServerRegisterThread.class.getSimpleName();
	}

	/**
	 * Start the CouncilMember registration thread
	 */
	public static boolean start() {
		// If the registration thread is already running
		if (registrationServer != null) {
			logger.warn("Registration thread is already running");
			return false;
		}

		// Create the required thread pool
		// 2x the expect count in-case of many client registrations
		pool = new ThreadPool(getName(), EXPECTED_REGISTRATIONS * 2);

		// Start accepting CouncilMember registrations in a separate thread using the ServerThreadManager
		return NameServer.threadManager.executeTask(ServerRegisterThread::startRegistrationListener);
	}


	/**
	 * Helper method for accepting CouncilMember registration connections
	 */
	@SuppressWarnings({ "java:S135" })
	private static void startRegistrationListener() {
		assert pool != null;

		// Create a socket manager to handle client connections
		ServerSocketManager socketManager = new ServerSocketManager(NameServer.configManager.getServerConnectionInfo());

		// Start the server socket used for accepting client registration connections
		registrationServer = socketManager.startServer(getName());

		// If the server socket doesn't exist
		if (registrationServer == null) {
			logger.error("Unable to start the server used for accepting client registration connections");
			return;
		}

		// Indicate that registration thread is now running and can accept registration connections
		acceptingConnections.set(true);

		// While the registration thread is accepting connections
		while (acceptingConnections.get()) {
			// Attempt to acquire a registration permit
			boolean acquired = acquireRegistrationPermit();

			// If the permit could not be acquired
			if (!acquired) {
				logger.error("Unable to acquire registration permit");
				continue;
			}

			// Accept an incoming client connections
			Socket client = ServerSocketUtils.acceptConnection(registrationServer);

			// If the connection does not exist
			if (client == null) {
				// Release the registration permit for potential clients to start their registration
				releaseRegistrationPermit();

				// If the initial registration phase has completed, continue listening indefinitely for re-registrations.
				if (completionLatch.getCount() == 0) {
					logger.trace("Server socket timed out, but initial registration complete. Continuing listen for re-registrations.");
					continue;
				}

				// If initial registration is not complete and the socket timed out, we break and enter the failure logic.
				break;
			}

			// Log that a registration attempt has been made
			logger.info("Received client connection, attempting to register client...");

			// If the maximum allows number of clients have been registered
			if (registrationCount() >= EXPECTED_REGISTRATIONS) {
				// Close the client socket, and release the registration permit
				handleMaxRegisterClients(client);

				// Release the registration permit for potential clients to start their registration
				releaseRegistrationPermit();

				// Continue accepting additional registration connections in-case an existing client disconnects
				continue;
			}

			// Handle the client connection in the registration handler thread pool
			pool.execute(() -> {
				// Attempt to register the client
				boolean successfulRegister = ServerRegistrationHandler.handleClientRegister(client);

				// Release the registration permit for potential clients to start their registration
				releaseRegistrationPermit();

				// If the client was not registered
				if (!successfulRegister) {
					return;
				}

				// Countdown the number of successful registrations
				requiredRegistrations.countDown();

				// Get the number of registered clients
				Integer registrationCount = registrationCount();

				// Log the number of registered clients
				logger.info("{}/{} clients have been registered", registrationCount, EXPECTED_REGISTRATIONS);

				// If all clients have been registered
				if (registrationCount.equals(EXPECTED_REGISTRATIONS)) {
					logger.info("All clients have been registered");
					completionLatch.countDown();
				}
			});
		}

		// Get the number of registered clients
		Integer registrationCount = registrationCount();

		// Only proceed to shutdown the server if registration is incomplete.
		if (registrationCount < EXPECTED_REGISTRATIONS) {
			// Log that required number of client registrations was not met
			logger.error("Only {}/{} clients have been registered, closing server", registrationCount, EXPECTED_REGISTRATIONS);
			completionLatch.countDown();

			// Stop threads
			boolean stopped = stopThreads();

			// If the threads were not stopped
			if (!stopped) {
				logger.warn("Unable to stop the threads for registrations");
			}
		}
	}


	/**
	 * Helper method for handling when the maximum number of clients has been reached
	 *
	 * @param client the client socket to close since registration cannot be processed
	 */
	private static void handleMaxRegisterClients(Socket client) {
		logger.warn("Rejecting client register as maximum allowed registrations reached");

		// Close the client socket
		boolean closed = ClientSocketUtils.closeConnection(client);

		// If the client socket could not be closed
		if (!closed) {
			logger.warn("Unable to close the client socket");
		}
	}


	/**
	 * Remove a client if disconnected
	 */
	public static void unregisterClient(@NotNull ClientConnection client) {
		// Deallocate the network slot
		NameServer.deallocateConnectionInfo(client.uuid());

		// Increment the number of required registration as one disconnected
		requiredRegistrations.countUp();

		// Get the number of registered clients
		Integer registrationCount = registrationCount();

		// Log the number of registered clients
		logger.info("{}/{} clients have been registered after disconnect", registrationCount, EXPECTED_REGISTRATIONS);
	}


	private static boolean stopThreads() {
		// Stop the thread
		boolean registerStopped = stop();

		// If the server could not be stopped
		if (!registerStopped) {
			logger.error("Failed to stop the register thread");
			return false;
		}

		// Stop the heartbeat thread
		boolean heartbeatStopped = ServerHeartbeatThread.stop();

		// If the heartbeat thread could not be stopped
		if (!heartbeatStopped) {
			logger.error("Failed to stop the heartbeat thread");
			return false;
		}

		// Log the successful stop
		logger.info("Register thread has been stopped");
		return true;
	}


	/**
	 * Stop the CouncilMember registration thread
	 */
	public static boolean stop() {
		// If the registration thread is not running
		if (registrationServer == null) {
			logger.warn("Registration thread is not running");
			return false;
		}

		// Indicate that registration thread should stop accepting new connections
		acceptingConnections.set(false);

		// Shutdown the server so that no new registration connections can be accepted
		shutdownServer();

		// Shutdown the thread pool used for handling client registration connections
		shutdownThreadPool();

		// Reset latches and semaphores
		reset();

		// Return that the registration thread has been stopped
		return true;
	}


	/**
	 * Helper method for resetting latches and semaphores
	 */
	private static void reset() {
		// Reset the number of attempted registrations
		attemptedRegistrations = new Semaphore(EXPECTED_REGISTRATIONS);

		// Reset the number of successful registrations
		requiredRegistrations = new BidirectionalLatch(EXPECTED_REGISTRATIONS);
	}


	/**
	 * Helper method for shutting down the server socket
	 */
	private static void shutdownServer() {
		// If the server socket does not exist
		if (registrationServer == null) {
			logger.warn("Cannot shutdown server as it does not exist");
			return;
		}

		// Stop accepting new registration connections by closing the server socket
		boolean closed = ServerSocketUtils.closeConnection(registrationServer);

		// If the server socket was not closed
		if (!closed) {
			logger.warn("Unable to close the server socket");
		}

		// Reset the server socket
		registrationServer = null;
	}


	/**
	 * Helper method for shutting down the thread pool used for handling registration connections
	 */
	private static void shutdownThreadPool() {
		// If the thread pool does not exist
		if (pool == null) {
			logger.warn("Cannot shutdown thread pool as it does not exist");
			return;
		}

		// Shutdown the thread pool
		boolean shutdown = pool.shutdown();

		// If the thread pool was not shutdown
		if (!shutdown) {
			logger.warn("Unable to shutdown the thread pool");
		}

		// Reset the thread pool
		pool = null;
	}


	/**
	 * Helper method for calculating the number of successfully registered clients
	 */
	public static Integer registrationCount() {
		// Get the number of remaining registrations
		Integer successful = requiredRegistrations.getCount();

		// If the number of remaining registrations could not be fetched
		if (successful == null) {
			// Default to all clients need to register
			return EXPECTED_REGISTRATIONS;
		}

		// Calculate how many were registered
		return EXPECTED_REGISTRATIONS - successful;
	}


	/**
	 * Waits until all expected clients have registered
	 */
	public static void awaitAllClientRegistrations() {
		// Wait for required clients to be registered (latch = 0)
		try {
			completionLatch.await();
		} catch (InterruptedException e) {
			logger.error("Interrupted while waiting for client registrations");
			return;
		}

		// If not all clients have been registered
		if (!allClientsRegistered()) {
			return;
		}

		// Remove the socket timeout for the server
		assert registrationServer != null;
		boolean removed = ServerSocketUtils.removeSocketTimeout(registrationServer);

		// If the server socket timeout was not removed
		if (!removed) {
			logger.warn("Register thread will soon not be able to handle mid-algorithm registrations");
			return;
		}

		// Log that the server socket timeout has been removed
		logger.info("Mid-algorithm client registrations is allowed in-case of client crash");
	}

	/**
	 * Check if all clients have been registered
	 *
	 * @return true if required clients have been registered, false otherwise
	 */
	public static boolean allClientsRegistered() {
		// Get the number of registered clients
		Integer registered = registrationCount();

		// Return if all clients have registered
		return registered.equals(EXPECTED_REGISTRATIONS);
	}



	/**
	 * Helper method for acquiring the registration semaphore
	 *
	 * @return boolean for if the permit was acquired
	 */
	private static boolean acquireRegistrationPermit() {
		try {
			// Wait until the permit is acquired
			attemptedRegistrations.acquire();

			// Return that the permit was granted
			return true;
		} catch (InterruptedException e) {
			// If unable to acquire the permit while accepting registration connections
			if (acceptingConnections.get()) {
				logger.error("Unable to acquire registration permit as semaphore was interrupted");
			}
			Thread.currentThread().interrupt();

			// Return that the permit was not granted
			return false;
		}
	}


	/**
	 * Helper method for releasing a registration permit
	 */
	private static void releaseRegistrationPermit() {
		// Release the permit
		attemptedRegistrations.release();
	}
}