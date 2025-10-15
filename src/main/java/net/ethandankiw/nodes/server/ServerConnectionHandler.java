package net.ethandankiw.nodes.server;

import java.io.InputStream;
import java.net.Socket;
import java.util.ArrayList;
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

import net.ethandankiw.core.crypto.KeyManager;
import net.ethandankiw.core.messaging.MessageFactory;
import net.ethandankiw.core.messaging.MessageHandler;
import net.ethandankiw.core.messaging.MessageVerifier;
import net.ethandankiw.core.socket.ClientSocketUtils;
import net.ethandankiw.core.socket.InputStreamUtils;
import net.ethandankiw.core.utils.UuidUtils;
import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.messages.PublicKeyMessage;
import net.ethandankiw.data.records.ClientConnection;
import net.ethandankiw.nodes.key.ServerKeyExchange;

public class ServerConnectionHandler {

	public static final Logger logger = LoggerFactory.getLogger(ServerConnectionHandler.class);

	// Thread-safe map to store persistent client connections
	private static final List<ClientConnection> clients = Collections.synchronizedList(new ArrayList<>());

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


	public static void handleClientConnection(@NotNull Socket clientSocket) {
		// Exchange keys with the client
		ClientConnection connection = ServerKeyExchange.performHandshake(clientSocket);

		// If the handshake could not be established
		if (connection == null) {
			logger.error("Unable to perform public key handshake with client");
			return;
		}

		// Store the client connection in the map
		clients.add(connection);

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
	 * Get a list of the connected clients
	 *
	 * @return list of connected clients
	 */
	public static @NotNull List<ClientConnection> getClients() {
		return Collections.unmodifiableList(clients);
	}

	/**
	 * Get a list of client sockets
	 */
	public static @NotNull List<Socket> getClientSockets() {
		return clients.stream().map((ClientConnection::socket)).toList();
	}
}
