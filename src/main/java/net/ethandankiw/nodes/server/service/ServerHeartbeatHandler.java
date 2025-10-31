package net.ethandankiw.nodes.server.service;

import java.net.Socket;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.messaging.MessageHandler;
import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.messages.generic.GenericMessage;
import net.ethandankiw.data.messages.heartbeat.HeartbeatRequest;
import net.ethandankiw.data.records.client.ClientConnection;
import net.ethandankiw.nodes.server.NameServer;

public class ServerHeartbeatHandler {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(ServerHeartbeatHandler.class);


	/**
	 * private Constructor
	 */
	private ServerHeartbeatHandler() {
	}


	/**
	 * Helper method for getting the name of the class
	 */
	public static @NotNull String getName() {
		return ServerHeartbeatHandler.class.getSimpleName();
	}


	/**
	 * Perform a heartbeat health check of a connected client
	 *
	 * @return true if alive, false if not
	 */
	public static boolean performHeartbeat(@NotNull ClientConnection client) {
		// Get the client's socket
		Socket socket = client.socket();

		// Check if the client connection has been closed server-side
		if (socket.isClosed()) {
			return false;
		}

		// Get the UUID of the sender and receiver
		UUID sender = NameServer.configManager.getServerUuid();
		UUID receiver = client.uuid();

		// Log that a heartbeat request is being sent to a client
		logger.trace("[{}] Sending heartbeat request to client {} ({})", getName(), client.name(), client.uuid());

		// Create a heart beat request message
		HeartbeatRequest message = new HeartbeatRequest(sender, receiver);

		// Send the message to the client
		boolean sent = MessageHandler.sendMessage(message, socket);

		// If the message could not be sent
		if (!sent) {
			logger.error("[{}] Heartbeat request could not be sent", getName());
			return false;
		}

		// Log that the heartbeat request has been sent
		logger.trace("[{}] Heartbeat request sent to client {} ({})", getName(), client.name(), client.uuid());

		// Receive a response back from the server
		GenericMessage response = MessageHandler.receiveMessage(socket);

		// If a response does not exist
		if (response == null) {
			logger.error("[{}] Heartbeat response could not be received", getName());
			return false;
		}

		// If the response message type is not a heartbeat success
		if (response.getType() != MessageType.HEARTBEAT_SUCCESS) {
			logger.error("[{}] Heartbeat response is not a success", getName());
			return false;
		}

		// Indicate alive client
		return true;
	}
}
