package net.ethandankiw.nodes.client.paxos;

import java.net.Socket;
import java.security.PublicKey;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.messaging.MessageHandler;
import net.ethandankiw.core.messaging.MessageSecurity;
import net.ethandankiw.data.messages.generic.GenericPaxosMessage;
import net.ethandankiw.data.messages.paxos.PaxosPrepareMessage;
import net.ethandankiw.data.records.client.ClientNetworkConfig;
import net.ethandankiw.data.records.paxos.PaxosNetworkConfig;
import net.ethandankiw.nodes.client.CouncilMember;
import net.ethandankiw.nodes.client.paxos.handlers.PrepareMessageHandler;

public class PaxosMessageHandler {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(PaxosMessageHandler.class);


	/**
	 * Private Constructor
	 */
	private PaxosMessageHandler() {
	}


	/**
	 * Handle any incoming client connections and their messages
	 */
	public static void handleClientConnection(@NotNull Socket client) {
		// Receive an incoming message from the client
		GenericPaxosMessage message = (GenericPaxosMessage) MessageHandler.receiveMessage(client);

		// If the message could not be received
		if (message == null) {
			logger.error("No message was received");
			return;
		}

		// Get the PAXOS config
		PaxosNetworkConfig paxosConfig = PaxosAlgorithm.getConfig();

		// If the config does not exist
		if (paxosConfig == null) {
			logger.error("PAXOS config does not exist");
			return;
		}

		// Get the local config for the sender
		ClientNetworkConfig senderConfig = paxosConfig.getConfigByUuid(message.getSender());

		// If the config does not exist
		if (senderConfig == null) {
			logger.error("Local client config does not exist");
			return;
		}

		// Get the public key for the client
		PublicKey publicKey = senderConfig.publicKey();

		// Verify and decrypt the message
		boolean decrypted = MessageSecurity.decryptMessage(message, publicKey);

		// If the message could not be decrypted
		if (!decrypted) {
			logger.error("Message could not be decrypted");
			return;
		}

		// Handle the paxos message
		GenericPaxosMessage response = handlePaxosMessage(message);

		// If no response exists
		if (response == null) {
			logger.error("No response message to send back to the client");
			return;
		}

		// Encrypt the message
		boolean encrypted = MessageSecurity.encryptPayload(response, publicKey);

		// If the message could not be encrypted
		if (!encrypted) {
			logger.error("Paxos {} message could not be encrypted", response.getType());
			return;
		}

		// Send response back to the client
		boolean sent = MessageHandler.sendMessage(response, client);

		// If the message was not sent
		if (!sent) {
			logger.error("Paxos {} message could not be sent", response.getType());
			return;
		}

		// Log the message send
		logger.info("Sent {} message to the client", response.getType());
	}


	private static @Nullable GenericPaxosMessage handlePaxosMessage(@NotNull GenericPaxosMessage message) {
		// Get the current client's uuid
		UUID clientUuid = CouncilMember.configManager.getNetworkUuid();

		// If the UUID does not exist
		if (clientUuid == null) {
			logger.error("Client UUID does not exist");
			return null;
		}

		// Handle the message depending on its type
		return switch (message.getType()) {
			case PAXOS_PREPARE -> PrepareMessageHandler.handleReceived((PaxosPrepareMessage) message, clientUuid);
			default -> {
				logger.error("Unknown message type: {}", message.getType());
				yield null;
			}
		};
	}
}