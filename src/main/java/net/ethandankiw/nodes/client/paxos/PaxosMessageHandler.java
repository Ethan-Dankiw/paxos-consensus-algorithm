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
import net.ethandankiw.data.records.server.ServerConnection;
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


	public static void handleMessage(@NotNull ServerConnection connection, @NotNull GenericPaxosMessage message) {
		// Get the current client's uuid
		UUID clientUuid = CouncilMember.configManager.getNetworkUuid();

		// If the UUID does not exist
		if (clientUuid == null) {
			logger.error("Client UUID does not exist");
			return;
		}

		// Handle the message depending on its type
		switch (message.getType()) {
			case PAXOS_PREPARE -> PrepareMessageHandler.handleReceived((PaxosPrepareMessage) message, clientUuid);
			default -> logger.error("Unknown message type: {}", message.getType());
		}
	}





}