package net.ethandankiw.nodes.client.paxos;

import java.net.Socket;
import java.security.PublicKey;
import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.messaging.MessageHandler;
import net.ethandankiw.core.messaging.MessageSecurity;
import net.ethandankiw.core.network.NetworkSimulator;
import net.ethandankiw.core.socket.ClientSocketUtils;
import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.messages.generic.GenericMessage;
import net.ethandankiw.data.messages.generic.GenericPaxosMessage;
import net.ethandankiw.data.messages.paxos.PaxosAcceptMessage;
import net.ethandankiw.data.messages.paxos.PaxosAnnounceMessage;
import net.ethandankiw.data.messages.paxos.PaxosPrepareMessage;
import net.ethandankiw.data.records.client.ClientNetworkConfig;
import net.ethandankiw.data.records.paxos.PaxosConnection;
import net.ethandankiw.data.records.paxos.PaxosNetworkConfig;
import net.ethandankiw.data.threads.ThreadPool;
import net.ethandankiw.nodes.client.CouncilMember;
import net.ethandankiw.nodes.client.paxos.handlers.AcceptMessageHandler;
import net.ethandankiw.nodes.client.paxos.handlers.AnnounceMessageHandler;
import net.ethandankiw.nodes.client.paxos.handlers.PrepareMessageHandler;
import net.ethandankiw.nodes.client.paxos.phase.PaxosPhaseOne;
import net.ethandankiw.nodes.client.paxos.phase.PaxosPhaseTwo;

public class PaxosMessageHandler {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(PaxosMessageHandler.class);


	/**
	 * Private Constructor
	 */
	private PaxosMessageHandler() {
	}


	/**
	 * Handles an incoming Paxos message (Acceptor/Learner logic) and returns a synchronous response.
	 *
	 * @param connection The connection details from the Proposer.
	 * @param message The decrypted Paxos message received.
	 * @return The appropriate Paxos response message (e.g., Promise, Reject, Accepted), or null if no response is
	 * required.
	 */
	public static @Nullable GenericPaxosMessage handleMessage(@NotNull PaxosConnection connection, @NotNull GenericPaxosMessage message) {
		// Handle the message depending on its type
		return switch (message.getType()) {
			case PAXOS_PREPARE -> PrepareMessageHandler.handlePrepareMessage(connection, (PaxosPrepareMessage) message);
			case PAXOS_ACCEPT -> AcceptMessageHandler.handleAcceptMessage(connection, (PaxosAcceptMessage) message);
			case PAXOS_ANNOUNCE -> AnnounceMessageHandler.handleAnnounceMessage((PaxosAnnounceMessage) message);
			default -> {
				logger.error("Cannot handle unknown message type: {}", message.getType());
				yield null;
			}
		};
	}


	/**
	 * Helper function for sending a message to all nodes in the PAXOS network
	 *
	 * @param proposedClient the UUID of the proposed client
	 * @param proposedNumber the number that is being proposed
	 */
	public static void sendMessage(@NotNull UUID proposedClient, @NotNull Long proposedNumber, @NotNull MessageType messageType) {
		// Get all the other nodes in the network
		PaxosNetworkConfig paxosConfig = PaxosAlgorithm.getConfig();

		// If the config does not exist
		if (paxosConfig == null) {
			logger.error("Paxos network config does not exist");
			return;
		}

		// Get the UUID of the local client
		UUID localUuid = CouncilMember.configManager.getNetworkUuid();

		// If the UUID does not exist
		if (localUuid == null) {
			logger.error("Local client UUID does not exist");
			return;
		}

		// Get the other nodes in the network
		List<ClientNetworkConfig> otherNodes = paxosConfig.getOtherConfigs(localUuid);

		// For each of the other nodes in the network
		for (ClientNetworkConfig config : otherNodes) {
			// Get the connection info for each client
			String host = config.host();
			int port = config.port();
			PublicKey publicKey = config.publicKey();
			UUID receiver = config.uuid();

			// Create the PAXOS message
			GenericPaxosMessage message;
			switch (messageType) {
				case PAXOS_PREPARE -> message = new PaxosPrepareMessage(localUuid, receiver);
				case PAXOS_ACCEPT -> message = new PaxosAcceptMessage(localUuid, receiver);
				default -> {
					logger.error("Cannot send unknown message type: {}", messageType);
					return;
				}
			}

			// Set the proposed leader and the proposal number to the current UNIX timestamp
			message.setProposedLeader(proposedClient);
			message.setProposalNumber(proposedNumber);

			// Encrypt the message
			boolean encrypted = MessageSecurity.encryptPayload(message, publicKey);

			// If the message was not encrypted
			if (!encrypted) {
				logger.error("Unable to encrypt the PAXOS message");
				continue;
			}

			// Log the sending of the prepare message
			logger.debug("Sending {} message to {} at {}:{}", message.getType(), proposedClient, host, port);

			// Handle the send for the client in the thread pool
			handleSend(host, port, message, publicKey);
		}
	}


	/**
	 * Helper method for processing the send for each client socket
	 *
	 * @param host the host to send the message to
	 * @param port the port the receiver is on
	 * @param message the message to send
	 * @param publicKey the public key of the sender (for encryption)
	 */
	@SuppressWarnings("java:S2583")
	private static void handleSend(@NotNull String host, int port, @NotNull GenericPaxosMessage message, @NotNull PublicKey publicKey) {
		// Get the PAXOS thread pool
		ThreadPool pool = PaxosAlgorithm.getThreadPool();

		// If the thread pool does not exist
		if (pool == null) {
			logger.error("Paxos thread pool does not exist");
			return;
		}

		// Submit a task to the thread pool to handle the sending of the prepare message
		pool.execute(() -> {
			// Outgoing message preparation delay/failure
			if (!NetworkSimulator.applySimulationDelay()) {
				logger.warn("Simulated failure during outgoing message preparation. Aborting send to {}:{}", host, port);
				return;
			}

			// Make a connection to the client node
			@Nullable Socket client = ClientSocketUtils.createSocket(host, port);

			// If the client socket does not exist
			if (client == null) {
				logger.error("Connection to the PAXOS client node does not exist");
				return;
			}

			// Send the message on a new thread in the pool
			boolean sent = MessageHandler.sendMessage(message, client);

			// If the message could not be sent
			if (!sent) {
				logger.error("{} message could not be sent to the client node", message.getType());
				ClientSocketUtils.closeConnection(client);
				return;
			}

			// Log the message send
			logger.debug("{} message was sent to {}:{}", message.getType(), host, port);
			logger.debug("Waiting for response...");

			// Incoming response processing delay/failure
			if (!NetworkSimulator.applySimulationDelay()) {
				logger.warn("Simulated failure during incoming response processing. Aborting response read from {}:{}", host, port);
				return;
			}

			// Receive a response message from the client
			GenericMessage response = MessageHandler.receiveMessage(client);

			// If no message was received
			if (response == null) {
				logger.error("No message was received from the client node");
				ClientSocketUtils.closeConnection(client);
				return;
			}

			// If the message is not a paxos message
			if (!(response instanceof GenericPaxosMessage paxosResponse)) {
				logger.error("Received a message that was not a paxos message from the client node");
				ClientSocketUtils.closeConnection(client);
				return;
			}

			// Decrypt the received message
			boolean decrypted = MessageSecurity.decryptMessage(paxosResponse, publicKey);

			// If the message could not be decrypted
			if (!decrypted) {
				logger.error("{} message could not be decrypted", paxosResponse.getType());
				ClientSocketUtils.closeConnection(client);
				return;
			}

			// If the message is an accepted proposed number (promise from phase 1b)
			if (paxosResponse.getType() == MessageType.PAXOS_PROMISE) {
				// Log that a promise was received
				logger.debug("Received Phase 1 {} response from {}:{}", MessageType.PAXOS_PROMISE, host, port);

				// Process the promise response
				PaxosPhaseOne.processPhase1Response(paxosResponse);
			} else if (paxosResponse.getType() == MessageType.PAXOS_ACCEPTED) {
				// If the proposed number is accepted from a proposer
				// Log that an accept message was received
				logger.debug("Received Phase 2 {} response from {}:{}", MessageType.PAXOS_ACCEPTED, host, port);

				// Process the accept message
				PaxosPhaseTwo.processPhase2Response(paxosResponse);
			}

			// Close the connection
			boolean closed = ClientSocketUtils.closeConnection(client);

			// If the client was not closed
			if (!closed) {
				logger.warn("Client was not closed");
			}
		});
	}
}