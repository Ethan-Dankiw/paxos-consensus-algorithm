package net.ethandankiw.nodes.client.paxos;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.utils.TimeUtils;
import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.messages.paxos.PaxosRejectMessage;
import net.ethandankiw.data.records.client.ClientNetworkConfig;
import net.ethandankiw.data.records.paxos.PaxosLeader;
import net.ethandankiw.data.records.paxos.PaxosNetworkConfig;
import net.ethandankiw.data.threads.ThreadPool;
import net.ethandankiw.nodes.client.CouncilMember;
import net.ethandankiw.nodes.client.paxos.phase.PaxosPhaseOne;

public class PaxosAlgorithm {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(PaxosAlgorithm.class);

	// The thread pool for Paxos asynchronous tasks
	private static @Nullable ThreadPool pool;

	// Full network configuration of all Paxos nodes (Acceptors/Proposers/Learners)
	private static @Nullable PaxosNetworkConfig config;

	// Number of nodes required for a quorum: (N / 2) + 1
	private static int quorumSize = 0;


	/**
	 * Private Constructor
	 */
	private PaxosAlgorithm() {
	}


	/**
	 * Helper method for getting the simple name of the thread
	 */
	public static @NotNull String getName() {
		return PaxosAlgorithm.class.getSimpleName();
	}


	/**
	 * Initialize the Paxos algorithm's configuration.
	 */
	public static boolean init(@NotNull List<ClientNetworkConfig> networkConfigs) {
		// Log that Paxos is being initialized
		logger.debug("Initializing Paxos Algorithm...");

		// Store the network configuration
		config = new PaxosNetworkConfig(networkConfigs);

		// Calculate the required quorum size
		int networkSize = networkConfigs.size();
		quorumSize = (networkSize / 2) + 1;

		// Calculate the total number of threads
		// N = Total number of nodes in the network
		// 1x Server Socket Thread
		// (N - 1)^2 x Incoming Request Threads <-- Squared node count since all nodes can initiate a quorum
		// (N - 1)^2 x Outgoing Request Threads
		// 1x Config Thread
		// Total 2 + 2(N - 1)^2 threads

		// Calculate (N - 1)^2
		double nodeCount = Math.pow(networkSize - 1f, 2);

		// Calculate the total thread count
		int threadCount = (int) (2 + (2 * nodeCount));

		// Create a Paxos thread pool. Use the network size as the max thread count.
		pool = new ThreadPool(getName(), threadCount);

		// Log the PAXOS network and quorum size
		logger.info("Paxos Initialized. Network Size: {}, Quorum Size: {}", networkSize, quorumSize);

		return true;
	}


	/**
	 * Start the election process for a user by its UUID
	 */
	public static void startElection(@NotNull UUID uuid) {
		// Get the current proposal number
		long currentProposalNumber = PaxosLeaderConfig.getCurrentLeader().proposalNumber().get();

		// Update the local Paxos leader config for the new proposal
		long newProposalNumber = currentProposalNumber + 1;
		if (newProposalNumber < TimeUtils.now()) {
			newProposalNumber = TimeUtils.now();
		}

		// Reset phase 1
		PaxosPhaseOne.reset();

		PaxosLeader newProposal = new PaxosLeader(uuid, new AtomicLong(newProposalNumber));
		PaxosLeaderConfig.setProposedLeader(newProposal);

		logger.info("Starting Paxos round with Proposal N={}", newProposalNumber);

		// Start Phase 1a: Send Prepare messages
		PaxosMessageHandler.sendMessage(uuid, newProposalNumber, MessageType.PAXOS_PREPARE);
	}


	public static void handleReject(@NotNull PaxosRejectMessage reject) {
		// Get the rejected proposal number
		String rawNumber = reject.getRawProposalNumber();
		if (rawNumber == null)
			return;
		long rejectedNumber = Long.parseLong(rawNumber);

		// Get the highest proposal received
		AtomicLong highestProposal = PaxosPhaseOne.getHighestProposalReceived();

		// Atomically update the highest proposal number seen
		long currentHighest = highestProposal.get();
		if (rejectedNumber > currentHighest) {
			highestProposal.compareAndSet(currentHighest, rejectedNumber);
		}

		logger.warn("Received REJECT (N={}) from {}. Highest seen N={}", rejectedNumber, reject.getSender(), highestProposal);
	}


	/**
	 * Update the Paxos algorithm's configuration when the network topology changes (e.g., client reconnects).
	 */
	public static boolean updateConfig(@NotNull List<ClientNetworkConfig> networkConfigs) {
		// Log that Paxos is being updated
		logger.debug("Updating Paxos Algorithm configuration...");

		// Store the new network configuration
		config = new PaxosNetworkConfig(networkConfigs);

		// Recalculate the required quorum size
		int networkSize = networkConfigs.size();
		quorumSize = (networkSize / 2) + 1;

		// Log that the paxos config has been updated
		logger.info("Paxos Config Updated. New Network Size: {}, New Quorum Size: {}", networkSize, quorumSize);

		return true;
	}


	/**
	 * Get the local config for the current client
	 *
	 * @return the local config if it exists, null otherwise
	 */
	public static @Nullable ClientNetworkConfig getLocalConfig() {
		// Get the UUID of the client
		UUID localUuid = CouncilMember.configManager.getNetworkUuid();

		// If the uuid of the client does not exist
		if (localUuid == null) {
			logger.error("Network UUID does not exist");
			return null;
		}

		// Get the PAXOS config
		PaxosNetworkConfig paxosConfig = PaxosAlgorithm.getConfig();

		// If the config does not exist
		if (paxosConfig == null) {
			logger.error("Network config does not exist");
			return null;
		}

		// Get the network config for the local client
		ClientNetworkConfig localConfig = paxosConfig.getConfigByUuid(localUuid);

		// If the local config does not exist
		if (localConfig == null) {
			logger.error("Local network config does not exist");
			return null;
		}

		// Return the local config
		return localConfig;
	}


	/**
	 * Helper to access the Paxos network config.
	 */
	public static @Nullable PaxosNetworkConfig getConfig() {
		return config;
	}


	/**
	 * Helper to access the Paxos quorum size.
	 */
	public static int getQuorumSize() {
		return quorumSize;
	}


	/**
	 * Helper to access the Paxos thread pool.
	 */
	public static @Nullable ThreadPool getThreadPool() {
		return pool;
	}


	/**
	 * Shutdown the heartbeat thread
	 *
	 * @return true if shutdown successfully, false otherwise
	 */
	public static boolean shutdown() {
		// If the thread pool does not exist
		if (pool == null) {
			return true;
		}

		// Attempt to shut down the heartbeat thread pool
		boolean shutdown = pool.shutdown();

		// If the thread pool could not be shutdown
		if (!shutdown) {
			logger.warn("Unable to shutdown the heartbeat thread pool");
			return false;
		}

		// Return shutdown success
		return true;
	}
}