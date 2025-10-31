package net.ethandankiw.nodes.client.threads;

import java.net.ServerSocket;
import java.net.Socket;
import java.security.PublicKey;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.messaging.MessageHandler;
import net.ethandankiw.core.messaging.MessageSecurity;
import net.ethandankiw.core.messaging.MessageSerializer;
import net.ethandankiw.core.socket.ServerSocketUtils;
import net.ethandankiw.data.messages.generic.GenericMessage;
import net.ethandankiw.data.records.client.ClientNetworkConfig;
import net.ethandankiw.data.records.paxos.PaxosNetworkConfig;
import net.ethandankiw.nodes.client.CouncilMember;
import net.ethandankiw.nodes.client.paxos.PaxosAlgorithm;

public class PaxosListenerThread {
	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(PaxosListenerThread.class);

	// Flag to control if the paxos algorithm should be listening for requests
	private static final @NotNull AtomicBoolean isRunning = new AtomicBoolean(true);

	// Server socket for the paxos listener
	private static @Nullable ServerSocket server;


	/**
	 * Private Constructor
	 */
	private PaxosListenerThread() {
	}

	/**
	 * Start listening for incoming PAXOS messages
	 */
	@SuppressWarnings("java:S2583")
	public static void startListening() {
		// Get the UUID of the client
		UUID localUuid = CouncilMember.configManager.getNetworkUuid();

		// If the uuid of the client does not exist
		if (localUuid == null) {
			logger.error("Network UUID does not exist");
			return;
		}

		// Get the PAXOS config
		PaxosNetworkConfig paxosConfig = PaxosAlgorithm.getConfig();

		// If the config does not exist
		if (paxosConfig == null) {
			logger.error("Network config does not exist");
			return;
		}

		// Get the network config for the local client
		ClientNetworkConfig localConfig = paxosConfig.getConfigByUuid(localUuid);

		// If the local config does not exist
		if (localConfig == null) {
			logger.error("Local network config does not exist");
			return;
		}

		// Get the host and port from the config
		String host = localConfig.host();
		Integer port = localConfig.port();

		// Create a server socket using the host and port to listen on
		server = ServerSocketUtils.createSocket(host, port);

		// If the server socket does not exist
		if (server == null) {
			logger.error("Could not create server socket on {}:{}", host, port);
			return;
		}

		// Forever accept connections from clients
		while (true) {
			// Accept a connection from the server
			Socket connection = ServerSocketUtils.acceptConnection(server);

			// If the connection does not exist
			if (connection == null) {
				logger.warn("Could not accept connection");
				continue;
			}

			// Receive a connection from a client
			GenericMessage message = MessageHandler.receiveMessage(connection);

			// If the message could not be received
			if (message == null) {
				logger.error("Unable to parse received message");
				continue;
			}

			// Get the UUID of the server
			UUID sender = message.getSender();

			// Get the config associated with the server
			ClientNetworkConfig senderConfig = paxosConfig.getConfigByUuid(sender);

			// If the config does not exist
			if (senderConfig == null) {
				logger.error("Received message from unknown sender");
				continue;
			}

			// Get the public key of the sender
			PublicKey senderKey = senderConfig.publicKey();

			// Decrypt the message
			boolean decrypted = MessageSecurity.decryptMessage(message, senderKey);

			// If the message could not be decrypted
			if (!decrypted) {
				logger.error("Unable to decrypt message");
				continue;
			}

			// Serialise the message
			String serial = MessageSerializer.serialize(message);
			logger.debug("Received Message: {}", serial);

			break;
		}


	}



	/**
	 * Shutdown the paxos listener thread
	 */
	public static void shutdown() {
		// If the server does not exist
		if (server == null) {
			return;
		}

		// Close the server
		boolean serverClosed = ServerSocketUtils.closeConnection(server);

		// If the server could not be closed
		if (!serverClosed) {
			logger.warn("Could not close paxos listener server socket");
		}
	}
}
