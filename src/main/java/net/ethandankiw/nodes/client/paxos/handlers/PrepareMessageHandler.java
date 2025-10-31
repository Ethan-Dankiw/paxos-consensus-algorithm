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
import net.ethandankiw.data.messages.paxos.PaxosPrepareMessage;
import net.ethandankiw.data.messages.paxos.PaxosPromiseMessage;
import net.ethandankiw.data.messages.paxos.PaxosRejectMessage;
import net.ethandankiw.data.records.paxos.PaxosConnection;
import net.ethandankiw.data.records.paxos.PaxosLeader;
import net.ethandankiw.nodes.client.CouncilMember;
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
	 * Handles a received Paxos Prepare message (Phase 1b) by an Acceptor.
	 *
	 * @param connection The connection details from the Proposer.
	 * @param message The received Prepare message.
	 * @return A PaxosPromiseMessage or PaxosRejectMessage.
	 */
	public static @Nullable GenericPaxosMessage handlePrepareMessage(@NotNull PaxosConnection connection, @NotNull PaxosPrepareMessage message) {
		// Incoming message processing delay/failure
		if (!NetworkSimulator.applySimulationDelay()) {
			logger.warn("Simulated failure during Prepare processing. Sending no response back to Proposer.");
			return null;
		}

		// Define the PAXOS message response
		GenericPaxosMessage response;

		// Get the UUID of the local client
		UUID clientUuid = CouncilMember.configManager.getNetworkUuid();
		if (clientUuid == null) {
			logger.error("Local client UUID does not exist");
			return null;
		}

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

		// Validate the proposal number against the existing leader (Acceptor's N-check: N' > N)
		boolean valid = PaxosLeaderConfig.validateProposedLeader(proposedLeaderUuid, proposalNumber);

		// Get the sender of the message (the Proposer)
		UUID receiver = message.getSender();

		// If the proposed number is valid
		if (valid) {
			// PROMISE: Acceptor promises not to consider proposals < N'.
			logger.info("Valid proposal N={}, sending PROMISE back to Proposer {}", proposalNumber, receiver);

			// Get the current highest accepted proposal (N_a, V_a)
			PaxosLeader accepted = PaxosLeaderConfig.getAcceptedProposal();

			// Get the accepted leader and number
			UUID acceptedLeader = accepted.leaderUuid();
			long acceptedNumber = accepted.proposalNumber().get();

			// Construct the promise message
			response = new PaxosPromiseMessage(clientUuid, receiver);

			// Set the promised proposal number (N')
			response.setProposalNumber(proposalNumber);

			// Include the highest previously accepted proposal (N_a, V_a) in the promise if N_a is > -1
			if (acceptedNumber > -1 && acceptedLeader != null) {
				response.setProposedLeader(acceptedLeader);
			}
		} else {
			// REJECT: Incoming N' is less than or equal to the highest promised N
			long highestPromisedN = PaxosLeaderConfig.getProposedLeader().proposalNumber().get();
			logger.trace("Invalid proposal N={}, sending REJECT back to Proposer {}. Highest promised N={}", proposalNumber, receiver, highestPromisedN);

			// Create the reject message
			response = new PaxosRejectMessage(clientUuid, receiver);

			// Set the highest promise number seen (N)
			response.setProposalNumber(highestPromisedN);
		}

		// Return the response, the PaxosListenerThread handles sending it via the connected socket
		return response;
	}
}