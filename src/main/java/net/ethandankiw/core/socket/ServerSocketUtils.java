package net.ethandankiw.core.socket;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.util.concurrent.TimeUnit;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.utils.TimeUtils;

public class ServerSocketUtils {

	private static final Logger logger = LoggerFactory.getLogger(ServerSocketUtils.class);


	private ServerSocketUtils() {
	}


	public static @Nullable ServerSocket createSocket(@NotNull String host, @NotNull Integer port) {
		// Ensure a valid port
		if (port < 0 || port > 65535) {
			logger.error("Cannot create socket as port is out of bounds");
			return null;
		}

		try {
			// Attempt to create a server socket
			ServerSocket socket = new ServerSocket(port);
			logger.trace("Server started on {}:{}", host, port);

			// Return the socket
			return socket;
		} catch (IOException ioe) {
			logger.error("Unable to create server socket: {}", ioe.getMessage());
		}

		// Default to no server
		return null;
	}


	public static @Nullable Socket acceptConnection(@NotNull ServerSocket server) {
		try {
			// Attempt to accept a connection from a client
			Socket client = server.accept();
			logger.trace("Client connected: {}", client.getInetAddress());

			return client;
		} catch (SocketTimeoutException ste) {
			logger.warn("Server socket has timed out");
		} catch (IOException ioe) {
			logger.warn("Unable to make a connection to the client: {}", ioe.getMessage());
		}

		// Default to no client connection
		return null;
	}


	public static boolean closeConnection(@NotNull ServerSocket server) {
		// If the server is already closed
		if (server.isClosed()) {
			return true;
		}

		try {
			// Attempt to close the server socket
			server.close();
			logger.debug("Server socket has been closed");

			// Return if the close was successful
			return server.isClosed();
		} catch (IOException ioe) {
			logger.error("Unable to close server socket: {}", ioe.getMessage());
		}

		// Default to failure
		return false;
	}


	public static boolean setTimeout(@NotNull ServerSocket server, @NotNull Integer duration, @NotNull TimeUnit unit)
			throws IllegalArgumentException {
		// Convert the duration to the correct time unit
		Integer timeout = TimeUtils.convertToMilliseconds(duration, unit);

		// If the timeout cannot be converted to milliseconds
		if (timeout == null) {
			logger.error("Unable to set server socket timeout as specified unit is invalid");
			return false;
		}

		// Format the unit to be contextual to the duration
		String stringUnit = unit.toString();
		String formattedUnit = (duration != 1 ? stringUnit : stringUnit.substring(0, stringUnit.length() - 1));

		// Debug the timeout value
		logger.trace("Setting server socket timeout to {} {}", duration, formattedUnit);

		// Set the timeout on the socket
		return setTimeout(server, timeout);
	}


	private static boolean setTimeout(@NotNull ServerSocket server, @NotNull Integer timeout)
			throws IllegalArgumentException {
		// If the duration is invalid
		if (timeout <= 0) {
			logger.error("Duration cannot be 0 or negative");
			return false;
		}

		try {
			// Set the socket timeout to the duration
			server.setSoTimeout(timeout);

			// Return a successful timeout change
			return true;
		} catch (SocketException ioe) {
			logger.error("Unable to set server socket timeout: {}", ioe.getMessage());
		}

		return false;
	}


	/**
	 * Disable a server's socket timeout
	 *
	 * @return boolean for if the socket timeout was removed
	 */
	public static boolean removeSocketTimeout(@NotNull ServerSocket server) {
		try {
			// Set the socket timeout to 0
			server.setSoTimeout(0);

			// Log that the socket has had its timeout removed
			logger.trace("Server socket timeout has been removed");

			// Return a successful timeout change
			return true;
		} catch (SocketException se) {
			logger.error("Unable to remove server socket timeout: {}", se.getMessage());
		}

		// Default to failure
		return false;
	}
}
