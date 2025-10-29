package net.ethandankiw.nodes.client.manager;

import java.net.Socket;
import java.util.concurrent.CountDownLatch;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.messaging.MessageHandler;
import net.ethandankiw.core.socket.ClientSocketUtils;
import net.ethandankiw.core.utils.UuidUtils;
import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.messages.generic.GenericMessage;
import net.ethandankiw.data.records.client.ClientConnection;
import net.ethandankiw.data.records.connection.ConnectionInfo;
import net.ethandankiw.data.records.server.ServerConnection;
import net.ethandankiw.data.threads.BidirectionalLatch;
import net.ethandankiw.nodes.client.CouncilMember;
import net.ethandankiw.nodes.handshake.ClientKeyHandshake;

public class ClientSocketManager {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(ClientSocketManager.class);

	// Store the connection information for the server socket
	private final @NotNull ConnectionInfo info;

	// Store the connection to the server
	private @Nullable ServerConnection connection;

	// Latch to indicate a connection to the server has been established
	private final @NotNull CountDownLatch latch = new CountDownLatch(1);


	/**
	 * Public Constructor
	 */
	public ClientSocketManager(@NotNull ConnectionInfo connectionInfo) {
		// Store the connection info to the server
		info = connectionInfo;
	}


	/**
	 * Make a connection to the server
	 *
	 * @return the connection to the server, null if not successful
	 */
	@SuppressWarnings("java:S2583")
	public @Nullable ServerConnection connectToServer() {
		// Get the host and port to start the server on
		String host = info.host();
		Integer port = info.port();

		// Create a connection to the server, then store it
		Socket socket = ClientSocketUtils.createSocket(host, port);

		// If the connection does not exist
		if (socket == null) {
			logger.error("Unable to make a connection to the server");
			return null;
		}

		// Perform public key handshake with the server
		connection = ClientKeyHandshake.performHandshake(socket,"CouncilMember");

		// If the handshake was not successful
		if (connection == null) {
			logger.error("Unable to perform public key handshake with server");
			ClientSocketUtils.closeConnection(socket);
			return null;
		}

		// Store the UUID assigned by the server
		CouncilMember.configManager.setNetworkUuid(connection.uuid());

		// Indicate a connection has been made
		latch.countDown();

		// Return the stored connection
		return connection;
	}


	/**
	 * Get the socket connection to the server
	 *
	 * @return the socket connection, or null if not connected
	 */
	public @Nullable ServerConnection getConnection() {
		return connection;
	}

	/**
	 * Wait for a connection to the server to be made
	 */
	public void awaitConnection() {
		try {
			latch.await();
		} catch (InterruptedException e) {
			logger.warn("Waiting for connection to the server was interrupted");
		}
	}
}