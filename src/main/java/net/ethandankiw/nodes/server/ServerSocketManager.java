package net.ethandankiw.nodes.server;

import java.net.ServerSocket;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.socket.ServerSocketUtils;
import net.ethandankiw.data.records.ConnectionInfo;

public class ServerSocketManager {

	public static final Logger logger = LoggerFactory.getLogger(ServerSocketManager.class);
	// Define how long the server should accept client connections for
	private static final Integer DURATION = 1;
	private static final TimeUnit DURATION_UNIT = TimeUnit.MINUTES;
	// Store the host the server socket was created on
	private static @Nullable String host;
	// Store the port the server socket is listening on
	private static @Nullable Integer port;


	private ServerSocketManager() {
	}


	/**
	 * Initialise the server socket manager with connection information for the server socket
	 *
	 * @return boolean for if the host + port were initialised
	 */
	public static boolean init() {
		// Get the connection information from the server config
		ConnectionInfo connection = ServerConfigManager.getServerConnectionInfo();

		// If the connection information exists
		if (connection == null) {
			logger.error("Unable to set connection information about the server socket");
			return false;
		}

		// Store the host and port in member fields
		host = connection.host();
		port = connection.port();

		// Return that it was set
		return true;
	}


	/**
	 * Start the server on the specified host and port
	 *
	 * @return the created server socket
	 */
	public static @Nullable ServerSocket startServer() {
		// If the host is invalid
		if (host == null) {
			logger.error("Cannot create server as there is no associated host");
			return null;
		}

		// If the port is invalid
		if (port == null) {
			logger.error("Cannot create server as there is no associated port");
			return null;
		}

		// Create and return a server socket
		ServerSocket server = ServerSocketUtils.createSocket(host, port);

		// If the server socket doesn't exist
		if (server == null) {
			logger.error("Unable to create server socket");
			return null;
		}

		// Check that the socket is listening on the correct port
		int localPort = server.getLocalPort();
		if (localPort != port) {
			logger.error("Server socket listening on port {} instead of {}", localPort, port);

			// Close the server
			closeServer(server);
			return null;
		}

		// Define a three-minute timeout on the server socket before deeming the network incomplete
		boolean timeoutSuccess = ServerSocketUtils.setTimeout(server, DURATION, DURATION_UNIT);

		// If the server socket does not have a set timeout
		if (!timeoutSuccess) {
			logger.error("Server socket does not have a timeout and will wait indefinitely for clients to connect");
			logger.error("Closing the server socket as it should only allow clients to connect within a small window");

			// Close the server socket
			closeServer(server);
			return null;
		}

		// Log that the server is now listening for connections
		logger.info("Server is now listening for connections from client nodes on {}:{}", host, localPort);

		// Format the unit to be contextual to the duration
		String stringUnit = DURATION_UNIT.toString();
		String formattedUnit = (DURATION != 1 ? stringUnit : stringUnit.substring(0, stringUnit.length() - 1));

		// Log that the server socket has a timeout
		logger.info("Server socket will accept connections within the next {} {}", DURATION, formattedUnit);

		// Return the created server
		return server;
	}


	/**
	 * Close the server socket
	 *
	 * @param server the server socket to close
	 */
	public static void closeServer(@NotNull ServerSocket server) {
		// Attempt to close the server socket
		boolean closed = ServerSocketUtils.closeConnection(server);

		// If the close attempt was not successful
		if (!closed) {
			logger.error("Unable to close server socket");
		}
	}
}
