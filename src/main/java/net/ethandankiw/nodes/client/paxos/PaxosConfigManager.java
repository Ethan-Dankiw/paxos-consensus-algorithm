package net.ethandankiw.nodes.client.paxos;

import java.net.Socket;
import java.security.PublicKey;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.messaging.MessageHandler;
import net.ethandankiw.core.socket.ClientSocketUtils;
import net.ethandankiw.core.utils.UuidUtils;
import net.ethandankiw.data.messages.paxos.PaxosElectMessage;
import net.ethandankiw.data.records.server.ServerConnection;
import net.ethandankiw.nodes.client.paxos.handlers.PrepareMessageHandler;

public class PaxosConfigManager {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(PaxosConfigManager.class);


	/**
	 * Private Constructor
	 */
	private PaxosConfigManager() {
	}


	/**
	 * Accept configuration
	 */
	public static void handleConfigurationMessages(@NotNull ServerConnection connectionInfo) {
		// Get the server connection socket, and its public key
		Socket serverConnection = connectionInfo.serverConnection();
		PublicKey publicKey = connectionInfo.publicKey();

		// Forever wait for incoming messages from the server
		while (serverConnection.isConnected()) {
			// Log that the client is waiting for an election message
			logger.info("Waiting for an election message from the NameServer...");

			// Receive a message
			PaxosElectMessage message = (PaxosElectMessage) MessageHandler.receiveMessage(serverConnection, publicKey);

			// If no message was received from the server
			if (message == null) {
				logger.error("Connection to NameServer was lost");
				ClientSocketUtils.closeConnection(serverConnection);
				break;
			}

			// Log that the client has received an election message
			logger.info("Received an election message");

			// Get the raw client UUID from the election message
			UUID uuid = UuidUtils.generateFrom(message.getRawClientUuid());

			// If the uuid does not exist
			if (uuid == null) {
				logger.error("Proposed client for the election does have a UUID to elect");
				continue;
			}

			// Send the prepare message to other nodes in the network
			PrepareMessageHandler.send(uuid);
		}
	}
}