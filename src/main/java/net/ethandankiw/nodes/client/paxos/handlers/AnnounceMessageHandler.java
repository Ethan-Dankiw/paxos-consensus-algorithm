package net.ethandankiw.nodes.client.paxos.handlers;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.network.NetworkSimulator;
import net.ethandankiw.core.utils.LongUtils;
import net.ethandankiw.core.utils.UuidUtils;
import net.ethandankiw.data.messages.generic.GenericPaxosMessage;
import net.ethandankiw.data.messages.paxos.PaxosAnnounceMessage;
import net.ethandankiw.data.messages.paxos.PaxosNoMessage;
import net.ethandankiw.data.records.paxos.PaxosLeader;
import net.ethandankiw.nodes.client.CouncilMember;
import net.ethandankiw.nodes.client.paxos.PaxosLeaderConfig;

public class AnnounceMessageHandler {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(AnnounceMessageHandler.class);


	/**
	 * Private Constructor
	 */
	private AnnounceMessageHandler() {
	}


	/**
	 * Handles a received Paxos Announce message (Learner phase).
	 *
	 * @param message The received ANNOUNCE message.
	 * @return no response message
	 */
	public static @Nullable GenericPaxosMessage handleAnnounceMessage(@NotNull PaxosAnnounceMessage message) {
		// Incoming message processing delay/failure
		if (!NetworkSimulator.applySimulationDelay()) {
			logger.warn("Simulated failure during Announce processing. Ignoring message.");
			return null;
		}

		// Get the proposed number and elected leader from the message
		Long proposedNumber = LongUtils.fromString(message.getRawProposalNumber());
		UUID electedLeader = UuidUtils.generateFrom(message.getRawProposedLeader());

		// If neither exist
		if (proposedNumber == null || electedLeader == null) {
			logger.error("Received invalid Announce message.");
			return null;
		}

		// Get the currently elected leader
		PaxosLeader currentLeader = PaxosLeaderConfig.getCurrentLeader();

		// Get the current consensus leader's proposal number
		long consensusNumber = currentLeader.proposalNumber().get();

		// If the announced proposal number is higher than the current consensus leader
		if (proposedNumber > consensusNumber) {
			// Create a new paxos leader with the proposed UUID and number
			PaxosLeader newLeader = new PaxosLeader(electedLeader, new AtomicLong(proposedNumber));

			// Set the current leader in the PAXOS config
			PaxosLeaderConfig.setCurrentLeader(newLeader);
			logger.warn("Learned new consensus leader: {} (N={})", electedLeader, proposedNumber);
		} else {
			logger.trace("Received stale Announce message N={}. Current N={}.", proposedNumber, consensusNumber);
		}

		// Get the UUID of the local client
		UUID clientUuid = CouncilMember.configManager.getNetworkUuid();
		assert clientUuid != null;

		// Create a new NO RESPONSE message since it's not needed
		return new PaxosNoMessage(clientUuid, clientUuid);
	}
}
