package net.ethandankiw.nodes.client.paxos;

import java.net.Socket;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.messaging.MessageHandler;
import net.ethandankiw.core.messaging.MessageSecurity;
import net.ethandankiw.core.socket.ClientSocketUtils;
import net.ethandankiw.core.utils.TimeUtils;
import net.ethandankiw.data.messages.generic.GenericPaxosMessage;
import net.ethandankiw.data.messages.paxos.PaxosAcceptedMessage;
import net.ethandankiw.data.messages.paxos.PaxosAnnounceMessage;
import net.ethandankiw.data.messages.paxos.PaxosPromiseMessage;
import net.ethandankiw.data.messages.paxos.PaxosRejectMessage;
import net.ethandankiw.data.records.client.ClientNetworkConfig;
import net.ethandankiw.data.records.paxos.PaxosLeader;
import net.ethandankiw.data.records.paxos.PaxosNetworkConfig;
import net.ethandankiw.data.threads.ThreadPool;
import net.ethandankiw.nodes.client.CouncilMember;
import net.ethandankiw.nodes.client.paxos.handlers.AcceptMessageHandler;
import net.ethandankiw.nodes.client.paxos.handlers.PrepareMessageHandler;
import net.ethandankiw.nodes.server.threads.ServerRegisterThread;

public class PaxosAlgorithm {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(PaxosAlgorithm.class);

	// The thread pool for Paxos asynchronous tasks
	private static @Nullable ThreadPool pool;

	// Full network configuration of all Paxos nodes (Acceptors/Proposers/Learners)
	private static @Nullable PaxosNetworkConfig config;

	// Number of nodes required for a quorum: (N / 2) + 1
	private static int quorumSize = 0;

	// State for the current round: stores all promise responses for the current proposal.
	// Map<UUID, PaxosPromiseMessage>
	private static final @NotNull ConcurrentHashMap<UUID, PaxosPromiseMessage> promiseResponses = new ConcurrentHashMap<>();

	// State for Phase 2: stores all accepted responses for the current proposal.
	// Map<UUID, PaxosAcceptedMessage>
	private static final @NotNull ConcurrentHashMap<UUID, PaxosAcceptedMessage> acceptedResponses = new ConcurrentHashMap<>();

	// State for the highest promise/reject proposal number received from an Acceptor.
	private static final AtomicLong highestProposalReceived = new AtomicLong(-1);

	// Flag to ensure Phase 2 starts only once per round
	private static final @NotNull AtomicBoolean phase2Started = new AtomicBoolean(false); // NEW FIELD


	/**
	 * Private Constructor
	 */
	private PaxosAlgorithm() {
	}

	/**
	 * Helper method for getting the simple name of the thread
	 */
	public static @NotNull String getName() {
		return ServerRegisterThread.class.getSimpleName();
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

		PaxosLeader newProposal = new PaxosLeader(uuid, new AtomicLong(newProposalNumber));
		PaxosLeaderConfig.setProposedLeader(newProposal);

		// Clear previous promise responses
		promiseResponses.clear();
		highestProposalReceived.set(newProposalNumber);

		// Reset the flag
		phase2Started.set(false);

		logger.info("Starting Paxos round with Proposal N={}", newProposalNumber);

		// Start Phase 1a: Send Prepare messages
		PaxosMessageHandler.sendMessage(uuid, newProposalNumber);
	}

	/**
	 * Processes a response message received from an Acceptor during Phase 1.
	 * This method is called from the synchronous send/receive loop in PrepareMessageHandler.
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
			case PaxosRejectMessage reject -> handleReject(reject);
			default -> logger.warn("Unexpected Paxos response type received: {}", response.getType());
		}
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
			case PaxosRejectMessage reject -> handleReject(reject); // Reuse existing Reject handler
			default -> logger.warn("Unexpected Paxos Phase 2 response type received: {}", response.getType());
		}
	}

	private static void handleAccepted(@NotNull PaxosAcceptedMessage accepted) {
		UUID sender = accepted.getSender();

		// The proposal number from the message payload.
		String rawNumber = accepted.getRawProposalNumber();
		if (rawNumber == null) return;
		long acceptedNumber = Long.parseLong(rawNumber);

		PaxosLeader currentProposal = PaxosLeaderConfig.getProposedLeader();
		if (acceptedNumber != currentProposal.proposalNumber().get()) {
			logger.debug("Received ACCEPTED for old proposal N={}. Current N={}. Ignoring.", acceptedNumber, currentProposal.proposalNumber().get());
			return;
		}

		// Record the accepted response
		acceptedResponses.put(sender, accepted);
		logger.debug("Received ACCEPTED from {}. Count: {}/{}", sender, acceptedResponses.size(), quorumSize);

		// Check for consensus (quorum for accepted messages)
		if (acceptedResponses.size() >= quorumSize) {
			// CRITICAL FIX: Atomically ensure Consensus completes only once.
			if (phase2Started.compareAndSet(true, false)) { // Flip the flag back to prevent duplicate completion
				logger.info("Consensus reached for Proposal N={}", acceptedNumber);
				completeConsensus(currentProposal);
			} else {
				logger.debug("Quorum reached for Proposal N={}, but consensus already completed. Ignoring redundant trigger.", acceptedNumber);
			}
		}
	}

	/**
	 * Finalizes the Paxos consensus once a quorum has accepted the proposal. (Learner logic)
	 */
	private static void completeConsensus(@NotNull PaxosLeader electedLeader) {
		// 1. Set the new consensus leader
		PaxosLeaderConfig.setCurrentLeader(electedLeader);
		logger.info("New Consensus Leader elected: {} (N={})", electedLeader.leaderUuid(), electedLeader.proposalNumber().get());

		// 2. Announce the result to all Learners/Nodes
		announceLeader(electedLeader);
	}


	/**
	 * Sends a final announcement message to all other nodes. (Learner logic)
	 */
	private static void announceLeader(@NotNull PaxosLeader electedLeader) {
		// Get all nodes in the network (including self)
		if (config == null || pool == null) return;

		UUID localUuid = CouncilMember.configManager.getNetworkUuid();
		if (localUuid == null) return;

		List<ClientNetworkConfig> allNodes = config.configs();

		// Send announcement to all nodes (Learners)
		for (ClientNetworkConfig nodeConfig : allNodes) {
			// Create announcement message
			PaxosAnnounceMessage announce = new PaxosAnnounceMessage(localUuid, nodeConfig.uuid());

			// Get the proposal number and leader UUID for the elected leader
			UUID electedUuid = electedLeader.leaderUuid();
			long electedNumber = electedLeader.proposalNumber().get();

			// If the elected leader has no UUID
			if (electedUuid == null) {
				logger.error("Elected leader does not have a UUID");
				return;
			};

			announce.setProposedLeader(electedUuid);
			announce.setProposalNumber(electedNumber);

			// Send the message asynchronously via the thread pool
			pool.execute(() -> {
				// We don't expect a synchronous response for an announcement message.
				Socket client = ClientSocketUtils.createSocket(nodeConfig.host(), nodeConfig.port());
				if (client != null) {
					// Use the node's public key for encryption
					MessageSecurity.encryptPayload(announce, nodeConfig.publicKey());
					MessageHandler.sendMessage(announce, client);
					ClientSocketUtils.closeConnection(client);
					logger.debug("Announced elected leader {} (N={}) to {}", electedLeader.leaderUuid(), electedLeader.proposalNumber().get(), nodeConfig.uuid());
				}
			});
		}
	}


	private static void handlePromise(@NotNull PaxosPromiseMessage promise) {
		UUID sender = promise.getSender();

		// The proposal number from the message payload.
		String rawNumber = promise.getRawProposalNumber();
		if (rawNumber == null) return;
		long promisedNumber = Long.parseLong(rawNumber);

		if (promisedNumber != PaxosLeaderConfig.getProposedLeader().proposalNumber().get()) {
			logger.debug("Received PROMISE for old proposal N={}. Current N={}. Ignoring.", promisedNumber, PaxosLeaderConfig.getProposedLeader().proposalNumber().get());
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
				startPhase2();
			}
		}
	}


	private static void handleReject(@NotNull PaxosRejectMessage reject) {
		// Get the rejected proposal number
		String rawNumber = reject.getRawProposalNumber();
		if (rawNumber == null) return;
		long rejectedNumber = Long.parseLong(rawNumber);

		// Atomically update the highest proposal number seen
		long currentHighest = highestProposalReceived.get();
		if (rejectedNumber > currentHighest) {
			highestProposalReceived.compareAndSet(currentHighest, rejectedNumber);
		}

		logger.warn("Received REJECT (N={}) from {}. Highest seen N={}", rejectedNumber, reject.getSender(), highestProposalReceived.get());
	}


	/**
	 * Starts Phase 2 (Accept).
	 */
	private static void startPhase2() {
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

		logger.info("Starting Paxos Phase 2: Sending Accept N={} for leader {}", proposalNumber, proposedLeaderUuid);

		// Start Phase 2a: Send Accept messages
		PaxosMessageHandler.sendMessage(proposedLeaderUuid, proposalNumber);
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