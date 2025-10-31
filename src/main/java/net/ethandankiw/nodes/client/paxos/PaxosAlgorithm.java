package net.ethandankiw.nodes.client.paxos;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.utils.TimeUtils;
import net.ethandankiw.data.messages.generic.GenericPaxosMessage;
import net.ethandankiw.data.messages.paxos.PaxosPromiseMessage;
import net.ethandankiw.data.messages.paxos.PaxosRejectMessage;
import net.ethandankiw.data.records.client.ClientNetworkConfig;
import net.ethandankiw.data.records.paxos.PaxosLeader;
import net.ethandankiw.data.records.paxos.PaxosNetworkConfig;
import net.ethandankiw.data.threads.ThreadPool;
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

	// State for the highest promise/reject proposal number received from an Acceptor.
	private static final AtomicLong highestProposalReceived = new AtomicLong(-1);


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
		logger.info("Initializing Paxos Algorithm...");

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

		logger.info("Starting Paxos round with Proposal N={}", newProposalNumber);

		// Start Phase 1a: Send Prepare messages
		PrepareMessageHandler.send(uuid, newProposalNumber);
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
			startPhase2();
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
	 * Placeholder for Phase 2 implementation.
	 */
	private static void startPhase2() {
		// TODO: Implement Phase 2: Accept
		logger.info("Phase 1 Quorum successful. Starting Phase 2 (Accept).");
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