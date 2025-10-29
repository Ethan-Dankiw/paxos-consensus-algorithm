package net.ethandankiw.nodes.server.manager;

import java.net.ServerSocket;
import java.util.concurrent.TimeUnit;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.socket.ServerSocketUtils;
import net.ethandankiw.data.records.connection.ConnectionInfo;

public class ServerSocketManager {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(ServerSocketManager.class);

	// Define the duration the server socket will listen for connections
	private static final @NotNull Integer DURATION = 10;

	// Define the duration time unit for the server socket
	private static final @NotNull TimeUnit DURATION_UNIT = TimeUnit.SECONDS;

	// Store the connection information for the server socket
	private final @NotNull ConnectionInfo info;

	// Store the server socket
	private @Nullable ServerSocket server;


	/**
	 * Public Constructor
	 */
	public ServerSocketManager(@NotNull ConnectionInfo connectionInfo) {
		// Store the connection info
		info = connectionInfo;
	}


	/**
	 * Start the server socket that listening for incoming requests on the defined host and port
	 *
	 * @return boolean for if the server socket was started
	 */
	@SuppressWarnings("java:S2583")
	public @Nullable ServerSocket startServer(@NotNull String name) {
		// Get the host and port to start the server on
		String host = info.host();
		Integer port = info.port();

		// Create and return a server socket
		server = ServerSocketUtils.createSocket(host, port);

		// If the server socket doesn't exist
		if (server == null) {
			logger.error("[{}] Unable to create server socket", name);
			return null;
		}

		// Define a three-minute timeout on the server socket before deeming the network incomplete
		boolean timeoutSuccess = ServerSocketUtils.setTimeout(server, DURATION, DURATION_UNIT);

		// If the server socket does not have a set timeout
		if (!timeoutSuccess) {
			logger.error("[{}] Server socket does not have a timeout and will wait indefinitely for clients to connect", name);
			logger.error("[{}] Closing the server socket as it should only allow clients to connect within a small window", name);

			// Attempt to close the server socket
			boolean closed = ServerSocketUtils.closeConnection(server);

			// If the close attempt was not successful
			if (!closed) {
				logger.error("[{}] Unable to close server socket", name);
			}
			return null;
		}

		// Log that the server is now listening for connections
		logger.info("[{}] Server is now listening for connections from client nodes on {}:{}", name, host, port);

		// Format the unit to be contextual to the duration
		String stringUnit = DURATION_UNIT.toString();
		String formattedUnit = (DURATION != 1 ? stringUnit : stringUnit.substring(0, stringUnit.length() - 1));

		// Log that the server socket has a timeout
		logger.info("[{}] Server socket will accept connections within the next {} {}", name, DURATION, formattedUnit);

		// Return the created server
		return server;
	}
}