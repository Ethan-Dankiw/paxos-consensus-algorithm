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
import net.ethandankiw.core.socket.ClientSocketUtils;
import net.ethandankiw.core.socket.ServerSocketUtils;
import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.messages.generic.GenericMessage;
import net.ethandankiw.data.messages.generic.GenericPaxosMessage;
import net.ethandankiw.data.records.client.ClientNetworkConfig;
import net.ethandankiw.data.records.paxos.PaxosConnection;
import net.ethandankiw.data.records.paxos.PaxosNetworkConfig;
import net.ethandankiw.data.records.server.ServerConnection;
import net.ethandankiw.data.threads.ThreadPool;
import net.ethandankiw.nodes.client.CouncilMember;
import net.ethandankiw.nodes.client.paxos.PaxosAlgorithm;
import net.ethandankiw.nodes.client.paxos.PaxosMessageHandler;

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
		// Get the PAXOS thread pool
		ThreadPool pool = PaxosAlgorithm.getThreadPool();

		// If the thread pool does not exist
		if (pool == null) {
			logger.error("Unable to start paxos listener, as paxos thread pool does not exist");
			return;
		}

		// Get the local network config
		ClientNetworkConfig localConfig = PaxosAlgorithm.getLocalConfig();

		// If the local config does not exist
		if (localConfig == null) {
			logger.error("Unable to start paxos listener, as local network config does not exist");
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
		while (isRunning.get()) {
			// Accept a connection from the server
			Socket socket = ServerSocketUtils.acceptConnection(server);

			// If the connection does not exist
			if (socket == null) {
				logger.warn("Could not accept connection");
				continue;
			}

			pool.execute(() -> {
				// Handle the connection in the paxos thread pool
				handleConnection(socket);

				// Close the client socket
				boolean closed = ClientSocketUtils.closeConnection(socket);

				// If the client socket was not closed
				if (!closed) {
					logger.warn("Connection to paxos node was not closed");
				}
			});
		}
	}

	/**
	 * Handle an incoming connection from a client
	 */
	public static void handleConnection(@NotNull Socket socket) {
		// Update the paxos config to be the latest
		PaxosNetworkConfig paxosConfig = PaxosAlgorithm.getConfig();

		// If the config does not exist
		if (paxosConfig == null) {
			logger.error("Network config does not exist");
			return;
		}

		// Receive a connection from a client
		GenericMessage message = MessageHandler.receiveMessage(socket);

		// If the message could not be received
		if (message == null) {
			logger.error("Unable to parse received message");
			return;
		}

		// If the message is not a paxos message
		if (!(message instanceof GenericPaxosMessage paxosMessage)) {
			logger.error("Received message is not a paxos message");
			return;
		}

		// Get the UUID of the server
		UUID sender = paxosMessage.getSender();

		// Get the config associated with the server
		ClientNetworkConfig senderConfig = paxosConfig.getConfigByUuid(sender);

		// If the config does not exist
		if (senderConfig == null) {
			logger.error("Unable to fetch sender config");
			return;
		}

		// Get the public key of the sender
		PublicKey senderKey = senderConfig.publicKey();

		// Decrypt the message
		boolean decrypted = MessageSecurity.decryptMessage(paxosMessage, senderKey);

		// If the message could not be decrypted
		if (!decrypted) {
			logger.error("Unable to decrypt message");
			return;
		}

		// Create a new paxos connection
		PaxosConnection connection = new PaxosConnection(sender, socket, senderKey);

		// Handle the paxos message
		GenericPaxosMessage response = PaxosMessageHandler.handleMessage(connection, paxosMessage);

		// If no response can be sent
		if (response == null) {
			logger.error("Unable to send a response back to the sender");
			return;
		}

		// If there is a message, but no response is needed
		if (message.getType() == MessageType.PAXOS_NO_RESPONSE) {
			return;
		}

		// Encrypt the message
		boolean encrypted = MessageSecurity.encryptPayload(response, senderKey);

		// If the message was not encrypted
		if (!encrypted) {
			logger.error("Unable to encrypt the response being sent to the sender");
			return;
		}

		// Send a response back to the sender
		boolean sent = MessageHandler.sendMessage(response, socket);

		// If the message was not sent
		if (!sent) {
			logger.warn("Response was not sent back to the sender");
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
