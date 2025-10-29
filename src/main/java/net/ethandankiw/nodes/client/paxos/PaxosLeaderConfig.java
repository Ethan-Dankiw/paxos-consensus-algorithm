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


	/**
	 * Private Constructor
	 */
	private PaxosLeaderConfig() {
	}


	/**
	 * Synchronously valid proposed leader
	 */
	public static boolean validateProposedLeader(@Nullable UUID leader, @NotNull Long proposalNumber) {
		// If the proposed leader does not exist
		if (leader == null) {
			logger.error("Proposed leader does not exist");
			return false;
		}

		// Get the current proposal number
		long currentProposalNum = proposedLeader.proposalNumber().get();

		// If the proposed number is greater than or equal to the current number
		if (proposalNumber > currentProposalNum) {
			return false;
		}

		// Set the new proposed leader
		proposedLeader = new PaxosLeader(leader, new AtomicLong(proposalNumber));

		// Return success
		return true;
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