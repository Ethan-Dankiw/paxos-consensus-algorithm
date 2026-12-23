package net.ethandankiw.core.socket;

import java.io.IOException;
import java.io.InputStream;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InputStreamUtils {

	private static final Logger logger = LoggerFactory.getLogger(InputStreamUtils.class);

	// Define a reasonable buffer size for a single JSON message
	private static final int BUFFER_SIZE = 131072; // 8 KB


	private InputStreamUtils() {
	}


	public static @Nullable InputStream getInputStream(@NotNull Socket client) {
		try {
			// Get the input stream
			return client.getInputStream();
		} catch (IOException ioe) {
			logger.error("Unable to get client socket input stream: {}", ioe.getMessage());
		}

		// Default to no stream
		return null;
	}


	public static @Nullable String readInputStream(@NotNull InputStream stream) {
		try {
			// Create a buffer to hold the incoming data
			byte[] buffer = new byte[BUFFER_SIZE];

			// Read data into the buffer
			int bytesRead = stream.read(buffer);

			// If no bytes were read, return null
			if (bytesRead <= 0) {
				return null;
			}

			// Convert the byte array to a string using UTF-8 encoding
			return new String(buffer, 0, bytesRead, StandardCharsets.UTF_8).trim();
		} catch (SocketTimeoutException ste) {
			logger.error("Unable to reader from sender socket as the socket has timed out");
		} catch (IOException ioe) {
			logger.error("Unable to read from client socket input stream: {}", ioe.getMessage());
		}

		// Default to an empty string
		return null;
	}


	public static boolean closeInputStream(@NotNull InputStream stream) {
		try {
			// Close the input stream
			stream.close();

			// Return that the stream was closed successfully
			return true;
		} catch (IOException ioe) {
			logger.error("Unable to close client socket input stream: {}", ioe.getMessage());
		}

		// Default to failed stream close
		return false;
	}
}
