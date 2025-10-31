package net.ethandankiw.nodes.client.paxos;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.records.paxos.PaxosLeader;

public class PaxosLeaderConfig {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(PaxosLeaderConfig.class);

	// Store the current leader information (proposal number + leader uuid)
	private static @NotNull PaxosLeader currentLeader = new PaxosLeader(null, new AtomicLong(-1));

	// Store the proposed leader information (proposal number + leader uuid)
	private static @NotNull PaxosLeader proposedLeader = new PaxosLeader(null, new AtomicLong(-1));

	// Store the highest accepted proposal for the Acceptor
	private static @NotNull PaxosLeader acceptedProposal = new PaxosLeader(null, new AtomicLong(-1)); // Highest N_a, V_a


	/**
	 * Private Constructor
	 */
	private PaxosLeaderConfig() {
	}


	/**
	 * Synchronously validates a proposed leader (N', V').
	 * For both Phase 1 (Prepare) and Phase 2 (Accept): Checks if N' >= N.
	 * If true, updates N and returns true (Promise/Accept).
	 */
	public static boolean validateProposedLeader(@Nullable UUID leader, @NotNull Long proposalNumber) {
		// If the proposed leader does not exist
		if (leader == null) {
			logger.error("Proposed leader does not exist");
			return false;
		}

		// Get the highest proposal number seen/promised (N)
		long highestPromisedNum = proposedLeader.proposalNumber().get();

		// If the proposed number is less than the current number
		if (proposalNumber < highestPromisedNum) {
			return false;
		}

		// Set the new proposed leader
		proposedLeader = new PaxosLeader(leader, new AtomicLong(proposalNumber));

		// Return success
		return true;
	}

	/**
	 * Records a successful acceptance of a proposal by the Acceptor.
	 * This is called by the Acceptor when processing an ACCEPT message that passes validation.
	 */
	public static void acceptProposal(@NotNull UUID leader, @NotNull Long proposalNumber) {
		// Accept the proposal
		acceptedProposal = new PaxosLeader(leader, new AtomicLong(proposalNumber));
	}

	/**
	 * Get the highest accepted proposal (N_a, V_a) seen by the Acceptor.
	 */
	public static @NotNull PaxosLeader getAcceptedProposal() {
		return acceptedProposal;
	}


	/**
	 * Get the current PAXOS leader
	 */
	public static @NotNull PaxosLeader getCurrentLeader() {
		return currentLeader;
	}


	/**
	 * Set a new PAXOS leader as the current leader
	 */
	public static void setCurrentLeader(@NotNull PaxosLeader leader) {
		currentLeader = leader;
	}


	/**
	 * Get the proposed PAXOS leader
	 */
	public static @NotNull PaxosLeader getProposedLeader() {
		return proposedLeader;
	}


	/**
	 * Set the proposed PAXOS leader
	 */
	public static void setProposedLeader(@NotNull PaxosLeader leader) {
		proposedLeader = leader;
	}
}