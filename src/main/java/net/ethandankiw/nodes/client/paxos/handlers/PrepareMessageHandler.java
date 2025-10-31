package net.ethandankiw.nodes.client.paxos.handlers;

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
import net.ethandankiw.core.socket.ClientSocketUtils;
import net.ethandankiw.core.utils.LongUtils;
import net.ethandankiw.core.utils.UuidUtils;
import net.ethandankiw.data.messages.generic.GenericMessage;
import net.ethandankiw.data.messages.generic.GenericPaxosMessage;
import net.ethandankiw.data.messages.paxos.PaxosPrepareMessage;
import net.ethandankiw.data.messages.paxos.PaxosPromiseMessage;
import net.ethandankiw.data.messages.paxos.PaxosRejectMessage;
import net.ethandankiw.data.records.client.ClientNetworkConfig;
import net.ethandankiw.data.records.paxos.PaxosLeader;
import net.ethandankiw.data.records.paxos.PaxosNetworkConfig;
import net.ethandankiw.data.threads.ThreadPool;
import net.ethandankiw.nodes.client.CouncilMember;
import net.ethandankiw.nodes.client.paxos.PaxosAlgorithm;
import net.ethandankiw.nodes.client.paxos.PaxosLeaderConfig;

public class PrepareMessageHandler {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(PrepareMessageHandler.class);


	/**
	 * Private Constructor
	 */
	private PrepareMessageHandler() {
	}


	/**
	 * Sent a prepare message to all the other nodes in the network
	 */
	public static void send(@NotNull UUID proposedClient, long proposalNumber) {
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

			// Create the PAXOS prepare message
			PaxosPrepareMessage message = new PaxosPrepareMessage(localUuid, receiver);

			// Set the proposed leader and the proposal number to the current UNIX timestamp
			message.setProposedLeader(proposedClient);
			message.setProposalNumber(proposalNumber);

			// Encrypt the message
			boolean encrypted = MessageSecurity.encryptPayload(message, publicKey);

			// If the message was not encrypted
			if (!encrypted) {
				logger.error("Unable to encrypt the PAXOS prepare message");
				continue;
			}

			// Log the sending of the prepare message
			logger.info("Sending message to {} at {}:{}", proposedClient, host, port);

			// Handle the send for the client in the thread pool
			handleSend(host, port, message, publicKey);
		}
	}


	/**
	 * Helper method for processing the send for each client socket
	 */
	@SuppressWarnings("java:S2583")
	public static void handleSend(@NotNull String host, int port, @NotNull PaxosPrepareMessage message, @NotNull PublicKey publicKey) {
		// Get the PAXOS thread pool
		ThreadPool pool = PaxosAlgorithm.getThreadPool();

		// If the thread pool does not exist
		if (pool == null) {
			logger.error("Paxos thread pool does not exist");
			return;
		}

		// Submit a task to the thread pool to handle the sending of the prepare message
		pool.execute(() -> {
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
				logger.error("PAXOS prepare message could not be sent to the client node");
				ClientSocketUtils.closeConnection(client);
				return;
			}

			// Log the message send
			logger.debug("PAXOS prepare message was sent to {}:{}", host, port);

			// Receive a response message from the client
			GenericMessage response = MessageHandler.receiveMessage(client);

			// If no message was received
			if (response == null) {
				logger.error("No message was received from the client node");
				ClientSocketUtils.closeConnection(client);
				return;
			}

			// Decrypt the received message
			boolean decrypted = MessageSecurity.decryptMessage(response, publicKey);

			// If the message could not be decrypted
			if (!decrypted) {
				logger.error("PAXOS prepare message could not be decrypted");
				ClientSocketUtils.closeConnection(client);
				return;
			}

			// Send the response to the central Paxos algorithm processor
			if (response instanceof GenericPaxosMessage paxosResponse) {
				logger.debug("Received Paxos response from {}:{}", host, port);
				PaxosAlgorithm.processPhase1Response(paxosResponse);
			} else {
				logger.error("Received unexpected message type {} as response to Prepare from {}:{}", response.getType(), host, port);
			}

			// Close the connection
			ClientSocketUtils.closeConnection(client);
		});
	}


	public static @Nullable GenericPaxosMessage handleReceived(@NotNull PaxosPrepareMessage message, @NotNull UUID clientUuid) {
		// Define the PAXOS message response
		GenericPaxosMessage response;

		// Get the proposal number from the message
		Long proposalNumber = LongUtils.fromString(message.getRawProposalNumber());

		// If the proposal number does not exist
		if (proposalNumber == null) {
			logger.error("Proposal number does not exist");
			return null;
		}

		// Log the prepare message
		UUID proposedLeaderUuid = UuidUtils.generateFrom(message.getRawProposedLeader());
		logger.info("Received Prepare request N={} from Proposer {}", proposalNumber, proposedLeaderUuid);

		// Validate the proposal number against the existing leader
		boolean valid = PaxosLeaderConfig.validateProposedLeader(proposedLeaderUuid, proposalNumber);

		// Get the sender of the message
		UUID receiver = message.getSender();

		// If the proposed number is higher than the current proposal number
		if (valid) {
			logger.trace("Valid proposal number, sending accept for the number: {}", proposalNumber);

			// Get the proposed leader
			PaxosLeader leader = PaxosLeaderConfig.getProposedLeader();
			UUID proposedLeader = leader.leaderUuid();
			long proposedNumber = leader.proposalNumber().get();

			// Construct the promise message
			response = new PaxosPromiseMessage(clientUuid, receiver);

			// Set the promised proposed number and proposed leader
			assert proposedLeader != null;
			response.setProposedLeader(proposedLeader);
			response.setProposalNumber(proposedNumber);
		} else {
			logger.trace("Invalid proposal number, sending reject for the number: {}", proposalNumber);

			// Create the reject message
			response = new PaxosRejectMessage(clientUuid, receiver);

			// Set the rejected promise number
			response.setProposalNumber(proposalNumber);
		}

		// Return the response
		return response;
	}
}