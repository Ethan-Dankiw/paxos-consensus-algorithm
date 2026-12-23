package net.ethandankiw.nodes.client.paxos.phase;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.messages.generic.GenericPaxosMessage;
import net.ethandankiw.data.messages.paxos.PaxosAcceptedMessage;
import net.ethandankiw.data.messages.paxos.PaxosRejectMessage;
import net.ethandankiw.data.records.paxos.PaxosLeader;
import net.ethandankiw.nodes.client.paxos.PaxosAlgorithm;
import net.ethandankiw.nodes.client.paxos.PaxosLeaderConfig;
import net.ethandankiw.nodes.client.paxos.PaxosMessageHandler;

public class PaxosPhaseTwo {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(PaxosPhaseTwo.class);

	// State for Phase 2: stores all accepted responses for the current proposal.
	private static final @NotNull ConcurrentHashMap<UUID, PaxosAcceptedMessage> acceptedResponses = new ConcurrentHashMap<>();

	// Flag to ensure the consensus leader is announced only once per round
	private static final @NotNull AtomicBoolean consensusReached = new AtomicBoolean(false);

	/**
	 * Private constructor
	 */
	private PaxosPhaseTwo() {
	}


	/**
	 * Starts Phase 2 (Accept).
	 */
	public static void startPhase2() {
		logger.info("Phase 1 Quorum successful. Starting Phase 2 (Accept).");

		// The Proposer determines the value V to propose (V = proposed leader UUID).
		// In a full implementation, it would choose the V associated with the highest N_a in all promises.
		// For this basic implementation, we default to the Proposer's own proposed value.
		PaxosLeader proposal = PaxosLeaderConfig.getProposedLeader();

		UUID proposedLeaderUuid = proposal.leaderUuid();
		assert proposedLeaderUuid != null;
		long proposalNumber = proposal.proposalNumber().get();

		// Clear previous accepted responses
		acceptedResponses.clear();
		consensusReached.set(false);

		logger.info("Starting Paxos Phase 2: Sending Accept N={} for leader {}", proposalNumber, proposedLeaderUuid);

		// Start Phase 2a: Send Accept messages
		PaxosMessageHandler.sendMessage(proposedLeaderUuid, proposalNumber, MessageType.PAXOS_ACCEPT);
	}


	/**
	 * Processes a response message received from an Acceptor during Phase 2.
	 */
	public static void processPhase2Response(@Nullable GenericPaxosMessage response) {
		if (response == null) {
			logger.warn("Received null Paxos Phase 2 response. Ignoring.");
			return;
		}

		// Check the response type
		switch (response) {
			case PaxosAcceptedMessage accepted -> handleAccepted(accepted);
			case PaxosRejectMessage reject -> PaxosAlgorithm.handleReject(reject); // Reuse existing Reject handler
			default -> logger.warn("Unexpected Paxos Phase 2 response type received: {}", response.getType());
		}
	}


	private static void handleAccepted(@NotNull PaxosAcceptedMessage accepted) {
		int quorumSize = PaxosAlgorithm.getQuorumSize();
		UUID sender = accepted.getSender();

		// The proposal number from the message payload.
		String rawNumber = accepted.getRawProposalNumber();
		if (rawNumber == null)
			return;
		long acceptedNumber = Long.parseLong(rawNumber);

		PaxosLeader currentProposal = PaxosLeaderConfig.getProposedLeader();
		if (acceptedNumber != currentProposal.proposalNumber().get()) {
			logger.debug("Received ACCEPTED for old proposal N={}. Current N={}. Ignoring.", acceptedNumber, currentProposal.proposalNumber()
																															.get());
			return;
		}

		// Record the accepted response
		acceptedResponses.put(sender, accepted);
		logger.debug("Received ACCEPTED from {}. Count: {}/{}", sender, acceptedResponses.size(), quorumSize);

		// Check for consensus (quorum for accepted messages)
		if (acceptedResponses.size() >= quorumSize) {
			if (consensusReached.compareAndSet(false, true)) {
				logger.info("Consensus reached for Proposal N={}", acceptedNumber);
				completeConsensus(currentProposal);
			}
		}
	}


	/**
	 * Finalizes the Paxos consensus once a quorum has accepted the proposal. (Learner logic)
	 */
	private static void completeConsensus(@NotNull PaxosLeader electedLeader) {
		// 1. Set the new consensus leader
		PaxosLeaderConfig.setCurrentLeader(electedLeader);
		logger.info("New Consensus Leader elected: {} (N={})", electedLeader.leaderUuid(), electedLeader.proposalNumber()
																										.get());

		// 2. Announce the result to all Learners/Nodes
		PaxosLearnPhase.announceLeader(electedLeader);
	}

}
