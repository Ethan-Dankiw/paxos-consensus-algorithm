package net.ethandankiw.nodes.server;

import java.io.InputStream;
import java.net.Socket;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.messaging.MessageFactory;
import net.ethandankiw.core.messaging.MessageVerifier;
import net.ethandankiw.core.socket.InputStreamUtils;
import net.ethandankiw.core.utils.UuidUtils;
import net.ethandankiw.data.messages.PublicKeyMessage;

public class ServerConnectionHandler {

	public static final Logger logger = LoggerFactory.getLogger(ServerConnectionHandler.class);

	// Thread-safe map to store persistent client connections
	private static final ConcurrentHashMap<UUID, Map.Entry<Socket, String>> clients = new ConcurrentHashMap<>();

	// Countdown latch for parsed client connections
	private static @Nullable CountDownLatch latch;


	// Private constructor to prevent instantiation
	private ServerConnectionHandler() {
	}

	/**
	 * Initializes the countdown latch for the expected number of connected clients
	 * Must be called before accepting clients.
	 * @param count The number of events (client registrations) to wait for.
	 */
	public static void initClientCount(int count) {
		latch = new CountDownLatch(count);
	}


	public static void handleClientConnection(@NotNull Socket client) {
		// Generate a UUID for the client
		UUID uuid = UuidUtils.generate();

		// Log that the client has connected
		logger.info("Client has been assigned the UUID: {}", uuid);

		// Get the input steam for the client socket (client -> server communication)
		InputStream stream = InputStreamUtils.getInputStream(client);

		// If the input stream does not exist
		if (stream == null) {
			logger.error("Unable to retrieve public key from the client as the input stream does not exist");
			return;
		}

		// Read from the input stream
		String input = InputStreamUtils.readInputStream(stream);

		// If there is no input data from the client
		if (input == null) {
			logger.error("No data was sent from the client");
			return;
		}

		// Create a PublicKeyMessage object from the input data
		PublicKeyMessage message = (PublicKeyMessage) MessageFactory.fromJson(input);

		// If the message does not exist
		if (message == null) {
			logger.error("Unable to parse client message");
			return;
		}

		// Verify that the message is valid
		boolean valid = MessageVerifier.verify(message);

		// If the payload is invalid
		if (!valid) {
			logger.error("Unable to verify client message");
			return;
		}

		// Get the public key from the message
		String publicKey = message.getPublicKey();

		// If the public key does not exist
		if (publicKey == null) {
			logger.error("Client did not send a public key");
			return;
		}

		// Store the client connection in the map
		clients.put(uuid, Map.entry(client, publicKey));

		// Decrement the latch count if it exists
		if (latch != null) {
			latch.countDown();
		}
	}


	/**
	 * Wait for all expected clients to connect
	 * This method blocks until the latch count reaches zero.
	 */
	public static void awaitClients() {
		// If there is no latch
		if (latch == null) {
			logger.error("Cannot await clients as the latch has not been initialized");
			return;
		}

		try {
			// Wait for all client connections to be handled
			latch.await();
		} catch (InterruptedException e) {
			logger.error("Awaiting clients was interrupted", e);
			Thread.currentThread().interrupt();
		}
	}


	/**
	 * Clear all connected clients from the map
	 */
	public static void clearClients() {
		clients.clear();
	}

	/**
	 * Get the number of currently connected clients
	 */
	public static int getClientCount() {
		return clients.size();
	}


	/**
	 * Get an unmodifiable view of the connected clients
	 *
	 * @return map of connected clients (UUID -> [Socket, PublicKey])
	 */
	public static @NotNull Map<UUID, Map.Entry<Socket, String>> getClients() {
		return Collections.unmodifiableMap(clients);
	}


	/**
	 * Get a list of the connected client's sockets
	 *
	 * @return list of connected client sockets
	 */
	public static @NotNull List<Socket> getClientSockets() {
		return clients.values().stream().map(Map.Entry::getKey).toList();
	}
}
