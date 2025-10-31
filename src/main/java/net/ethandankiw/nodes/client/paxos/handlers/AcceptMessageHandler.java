package net.ethandankiw.nodes.client.paxos.handlers;

import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.network.NetworkSimulator;
import net.ethandankiw.core.utils.LongUtils;
import net.ethandankiw.core.utils.UuidUtils;
import net.ethandankiw.data.messages.generic.GenericPaxosMessage;
import net.ethandankiw.data.messages.paxos.PaxosAcceptMessage;
import net.ethandankiw.data.messages.paxos.PaxosAcceptedMessage;
import net.ethandankiw.data.messages.paxos.PaxosRejectMessage;
import net.ethandankiw.data.records.paxos.PaxosConnection;
import net.ethandankiw.data.records.paxos.PaxosLeader;
import net.ethandankiw.nodes.client.CouncilMember;
import net.ethandankiw.nodes.client.paxos.PaxosLeaderConfig;

public class AcceptMessageHandler {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(AcceptMessageHandler.class);


	/**
	 * Private Constructor
	 */
	private AcceptMessageHandler() {
	}


	/**
	 * Handles a received Paxos Accept message (Phase 2b) by an Acceptor.
	 *
	 * @param connection The connection details from the Proposer.
	 * @param message The received ACCEPT message.
	 * @return A PaxosAcceptedMessage or PaxosRejectMessage, or null.
	 */
	public static @Nullable GenericPaxosMessage handleAcceptMessage(@NotNull PaxosConnection connection, @NotNull PaxosAcceptMessage message) {
		// Incoming message processing delay/failure
		if (!NetworkSimulator.applySimulationDelay()) {
			logger.warn("Simulated failure during Accept processing. Sending no response back to Proposer.");
			return null;
		}

		// Define the PAXOS message response
		GenericPaxosMessage response;

		// Get the UUID of the local client
		UUID clientUuid = CouncilMember.configManager.getNetworkUuid();
		assert clientUuid != null;

		// Get the proposal number and proposed leader from the message
		Long proposalNumber = LongUtils.fromString(message.getRawProposalNumber());
		UUID proposedLeaderUuid = UuidUtils.generateFrom(message.getRawProposedLeader());

		// If neither values exist
		if (proposalNumber == null || proposedLeaderUuid == null) {
			logger.error("Received Accept message with invalid proposal details");
			return null;
		}

		// Log that an accept request was received
		logger.info("Received Accept request N={} for leader {} from Proposer {}", proposalNumber, proposedLeaderUuid, connection.uuid());

		// If the proposed number is higher than the current number
		boolean valid = PaxosLeaderConfig.validateProposedLeader(proposedLeaderUuid, proposalNumber);

		// Get the receiver UUID from the message
		// Proposer is the receiver of the response
		UUID proposer = message.getSender();

		// If the proposed number is valid
		if (valid) {
			// Log that the proposal number is valid
			logger.trace("Accepting proposal N={}, recording as accepted.", proposalNumber);

			// Accept the proposed leader and number
			PaxosLeaderConfig.acceptProposal(proposedLeaderUuid, proposalNumber);

			// Create an accept message to send back to the sender
			response = new PaxosAcceptedMessage(clientUuid, proposer);

			// Set the accepted proposal number and leader in the message payload
			response.setProposedLeader(proposedLeaderUuid);
			response.setProposalNumber(proposalNumber);
		} else {
			// If the proposal number is lower than what is promised

			// Get the proposed leader
			PaxosLeader proposedLeader = PaxosLeaderConfig.getProposedLeader();

			// Get the highest promised number from the proposed leader
			long highestPromise = proposedLeader.proposalNumber().get();

			// Log that a high promise number exists, thus rejecting the accept
			logger.trace("Rejecting proposal N={} due to higher promised N={}", proposalNumber, highestPromise);

			// Create a reject message to send back to the sender
			response = new PaxosRejectMessage(clientUuid, proposer);

			// Set the highest promise number seen
			response.setProposalNumber(highestPromise);
		}

		// Return the response
		return response;
	}
}
