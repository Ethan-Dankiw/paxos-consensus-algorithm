package net.ethandankiw.socket;

import java.io.IOException;
import java.io.InputStream;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InputStreamUtils {

	private static final Logger logger = LoggerFactory.getLogger(InputStreamUtils.class);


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


	public static @Nullable String readInputStream(@NotNull InputStream stream) throws SocketTimeoutException {
		try {
			// Read all the data from the stream
			byte[] bytes = stream.readAllBytes();

			// Convert the byte array to a string using UTF-8 encoding
			return new String(bytes, StandardCharsets.UTF_8);
		} catch (SocketTimeoutException ste) {
			// Re-throw the timeout exception so it can be handled by the caller
			throw ste;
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
