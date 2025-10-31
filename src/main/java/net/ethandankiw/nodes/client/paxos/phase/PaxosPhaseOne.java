package net.ethandankiw.nodes.client.paxos.phase;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.messages.generic.GenericPaxosMessage;
import net.ethandankiw.data.messages.paxos.PaxosPromiseMessage;
import net.ethandankiw.data.messages.paxos.PaxosRejectMessage;
import net.ethandankiw.nodes.client.paxos.PaxosAlgorithm;
import net.ethandankiw.nodes.client.paxos.PaxosLeaderConfig;

public class PaxosPhaseOne {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(PaxosPhaseOne.class);

	// State for Phase 1: stores all promise responses for the current proposal.
	private static final @NotNull ConcurrentHashMap<UUID, PaxosPromiseMessage> promiseResponses = new ConcurrentHashMap<>();

	// State for the highest promise/reject proposal number received from an Acceptor.
	private static final AtomicLong highestProposalReceived = new AtomicLong(-1);

	// Flag to ensure Phase 2 starts only once per round
	private static final @NotNull AtomicBoolean phase2Started = new AtomicBoolean(false);


	/**
	 * Private constructor
	 */
	private PaxosPhaseOne() {
	}


	/**
	 * Resets state for a new election round. Must be called by PaxosAlgorithm.startElection().
	 */
	public static void reset() {
		promiseResponses.clear();
		phase2Started.set(false);
	}


	/**
	 * Processes a response message received from an Acceptor during Phase 1. This method is called from the synchronous
	 * send/receive loop in PrepareMessageHandler.
	 */
	public static void processPhase1Response(@Nullable GenericPaxosMessage response) {
		// If the response does not exist
		if (response == null) {
			logger.warn("Received null Paxos response. Ignoring.");
			return;
		}

		switch (response) {
			// Check the response type
			case PaxosPromiseMessage promise -> handlePromise(promise);
			case PaxosRejectMessage reject -> PaxosAlgorithm.handleReject(reject);
			default -> logger.warn("Unexpected Paxos response type received: {}", response.getType());
		}
	}


	private static void handlePromise(@NotNull PaxosPromiseMessage promise) {
		int quorumSize = PaxosAlgorithm.getQuorumSize();
		UUID sender = promise.getSender();

		// The proposal number from the message payload.
		String rawNumber = promise.getRawProposalNumber();
		if (rawNumber == null)
			return;
		long promisedNumber = Long.parseLong(rawNumber);

		if (promisedNumber != PaxosLeaderConfig.getProposedLeader().proposalNumber().get()) {
			logger.debug("Received PROMISE for old proposal N={}. Current N={}. Ignoring.", promisedNumber, PaxosLeaderConfig.getProposedLeader()
																															 .proposalNumber()
																															 .get());
			return;
		}

		// Record the promise response
		promiseResponses.put(sender, promise);
		logger.debug("Received PROMISE from {}. Count: {}/{}", sender, promiseResponses.size(), quorumSize);

		// Check for quorum after a promise
		if (promiseResponses.size() >= quorumSize) {
			logger.info("Quorum reached for Proposal N={}", promisedNumber);

			// If phase 2 has already started
			if (phase2Started.compareAndSet(false, true)) {
				PaxosPhaseTwo.startPhase2();
			}
		}
	}


	/**
	 * Get the highest proposal number
	 *
	 * @return the highest proposal number
	 */
	public static AtomicLong getHighestProposalReceived() {
		return highestProposalReceived;
	}
}
