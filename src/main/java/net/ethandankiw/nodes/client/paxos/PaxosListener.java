package net.ethandankiw.nodes.client.paxos;

import java.net.ServerSocket;
import java.net.Socket;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.socket.ServerSocketUtils;
import net.ethandankiw.data.records.client.ClientNetworkConfig;
import net.ethandankiw.data.records.server.ServerConnection;

public class PaxosListener {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(PaxosListener.class);

	// Network Config for the listener
	private final ClientNetworkConfig networkConfig;

	// The thread pool for PAXOS
	private final @NotNull PaxosThreadPool threadPool;

	// The socket PAXOS is listening for requests on
	private @Nullable ServerSocket serverSocket;

	// Boolean for if the listener is active
	private boolean listening;


	/**
	 * Public Constructor
	 */
	public PaxosListener(@NotNull ClientNetworkConfig config, int threadCount) {
		// Load the config
		networkConfig = config;

		// Initialise the listening variable
		listening = false;

		// Create the PAXOS thread pool
		threadPool = new PaxosThreadPool(threadCount);
	}


	/**
	 * Start listening for requests on the assigned socket
	 */
	@SuppressWarnings({ "java:S2583", "java:S3516" })
	public boolean startListening() {
		// If the listener is already running
		if (listening) {
			logger.warn("Cannot start PAXOS listener as it is already running");
			return true;
		}

		// Create the server socket
		ServerSocket socket = ServerSocketUtils.createSocket(networkConfig.host(), networkConfig.port());

		// If the socket does not exist
		if (socket == null) {
			logger.error("Unable to create server socket for the listener");
			return false;
		}

		// Store the server socket
		this.serverSocket = socket;

		// Return successful listener start
		listening = true;
		return true;
	}


	/**
	 * Accept requests from clients while the socket is running
	 */
	public boolean startAcceptingConnections() {
		// If the server socket does not exist, or is not listening
		if (!listening || serverSocket == null) {
			logger.error("Cannot start PAXOS listener as it is not running");
			logger.error("Call `PaxosListener.startListening() to start the server socket`");
			return false;
		}

		// Execute the accepting of client connections in the thread pool
		this.threadPool.execute(() -> acceptConnections(serverSocket));

		// Return that the listener is accepting connections
		return true;
	}


	/**
	 * Helper method for running the listener in the PAXOS thread pool
	 */
	private void acceptConnections(@NotNull ServerSocket serverSocket) {
		// Log that the server is accepting requests
		logger.trace("PAXOS is accepting client connections on {}:{}", networkConfig.host(), networkConfig.port());

		try {
			while (listening) {
				// Accept a connection from a client
				Socket client = ServerSocketUtils.acceptConnection(serverSocket);

				// If the client socket does not exist
				if (client == null) {
					logger.error("PAXOS listener accepted a client connection that does not exist");
					continue;
				}

				// Handle the client message
				PaxosMessageHandler.handleClientConnection(client);
			}
		} finally {
			// Stop the listener when no longer listening or error is caught
			stopListening();
		}
	}


	/**
	 * Start the config thread that will receive configuration changes from the NameServer
	 */
	public void startConfigThread(@NotNull ServerConnection connectionInfo) {
		// Handle requests in the PAXOS config manager
		this.threadPool.execute(() -> PaxosConfigManager.handleConfigurationMessages(connectionInfo));
	}


	/**
	 * Shutdown the listener and its thread pools
	 */
	public boolean shutdown() {
		// Stop the listener
		stopListening();

		// Close the thread pool
		boolean closed = this.threadPool.shutdown();

		// If the thread pool could not be closed
		if (!closed) {
			logger.warn("Unable to close the PAXOS thread pool");
		}

		// Return successful shutdown
		return true;
	}


	/**
	 * Stop listening
	 */
	private void stopListening() {
		// If the listener is not running
		if (!listening || serverSocket == null) {
			logger.warn("Cannot stop PAXOS listener as it is not running");
			return;
		}

		// Close the server socket
		boolean closed = ServerSocketUtils.closeConnection(serverSocket);

		// If the server socket could not be closed
		if (!closed) {
			logger.warn("Unable to close the PAXOS listener socket");
		}

		// Remove the server socket
		this.serverSocket = null;

		// Return successful listener stop
		listening = false;
	}

	/**
	 * Get the thread pool
	 */
	public @NotNull PaxosThreadPool getThreadPool() {
		return threadPool;
	}
}