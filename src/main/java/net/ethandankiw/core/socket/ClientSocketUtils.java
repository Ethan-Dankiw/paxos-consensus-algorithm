package net.ethandankiw.core.socket;

import java.io.IOException;
import java.net.Socket;
import java.net.SocketException;
import java.util.concurrent.TimeUnit;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.utils.TimeUtils;

public class ClientSocketUtils {

	private static final Logger logger = LoggerFactory.getLogger(ClientSocketUtils.class);


	private ClientSocketUtils() {
	}


	/**
	 * Opens a socket connection from a client to a server.
	 *
	 * @param host The IP address or hostname of the server.
	 * @param port The port number of the server.
	 * @return An Optional containing the client socket if the connection is successful, otherwise an empty Optional.
	 */
	public static @Nullable Socket createSocket(String host, @NotNull Integer port) {
		// Ensure a valid port
		if (port < 0 || port > 65535) {
			logger.error("Cannot create socket as port is out of bounds");
			return null;
		}

		try {
			// Attempt to create a connection to the server socket
			Socket client = new Socket(host, port);
			logger.info("Successfully connected to server at {}:{}", host, port);

			// Return the socket
			return client;
		} catch (IOException ignored) {
			logger.error("Failed to connect to server at {}:{}", host, port);

			// Default to no client socket
			return null;
		}
	}


	public static boolean closeConnection(@NotNull Socket client) {
		// If the socket is already closed
		if (client.isClosed()) {
			logger.error("Client socket already closed");
			return true;
		}

		try {
			// Attempt to close the client socket
			client.close();
			logger.debug("Client socket has been closed");

			// Return if the close was successful
			return client.isClosed();
		} catch (IOException ioe) {
			logger.error("Unable to close client socket: {}", ioe.getMessage());
		}

		// Default to failure
		return false;
	}


	public static boolean setTimeout(@NotNull Socket client, @NotNull Integer duration, @NotNull TimeUnit unit) {
		// Convert the duration to the correct time unit
		Integer timeout = TimeUtils.convertToMilliseconds(duration, unit);

		// If the timeout cannot be converted to milliseconds
		if (timeout == null) {
			logger.error("Unable to set client socket timeout as specified unit is invalid");
			return false;
		}

		// Format the unit to be contextual to the duration
		String stringUnit = unit.toString();
		String formattedUnit = (duration != 1 ? stringUnit : stringUnit.substring(0, stringUnit.length() - 1));

		// Debug the timeout value
		logger.debug("Setting client socket timeout to {} {}", duration, formattedUnit);

		// Set the timeout on the socket
		return setTimeout(client, timeout);
	}


	private static boolean setTimeout(@NotNull Socket client, @NotNull Integer timeout)
			throws IllegalArgumentException {
		// If the duration is invalid
		if (timeout <= 0) {
			logger.error("Duration cannot be 0 or negative");
			return false;
		}

		try {
			// Set the socket timeout to the duration
			client.setSoTimeout(timeout);

			// Return a successful timeout change
			return true;
		} catch (SocketException ioe) {
			logger.error("Unable to set client socket timeout: {}", ioe.getMessage());
		}

		return false;
	}
}
