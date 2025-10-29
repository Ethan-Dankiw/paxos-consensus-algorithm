package net.ethandankiw.nodes.client.paxos;

import java.util.List;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.records.client.ClientNetworkConfig;
import net.ethandankiw.data.records.paxos.PaxosNetworkConfig;
import net.ethandankiw.data.records.server.ServerConnection;
import net.ethandankiw.nodes.client.CouncilMember;

public class PaxosAlgorithm {

	public static final Logger logger = LoggerFactory.getLogger(PaxosAlgorithm.class);

	// Store the PAXOS config
	private static @Nullable PaxosNetworkConfig paxosConfig;

	// Store the listener
	private static @Nullable PaxosListener listener;


	/**
	 * Private constructor
	 */
	private PaxosAlgorithm() {
	}


	/**
	 * Initialise the PAXOS algorithm
	 *
	 * @param configs list of client network configs
	 * @param connectionInfo connection info to the name server
	 */
	public static boolean init(@NotNull List<ClientNetworkConfig> configs, @NotNull ServerConnection connectionInfo) {
		// Store the PAXOS config
		paxosConfig = new PaxosNetworkConfig(configs);

		// Get the network config for the local client
		ClientNetworkConfig localConfig = paxosConfig.getConfigByUuid(CouncilMember.configManager.getNetworkUuid());

		// If the local config does not exist
		if (localConfig == null) {
			logger.error("Local network config does not exist for the provided UUID");
			return false;
		}

		// Calculate the total number of threads
		// N = Total number of nodes in the network
		// 1x Server Socket Thread
		// (N - 1)^2 x Incoming Request Threads <-- Squared node count since all nodes can initiate a quorum
		// (N - 1)^2 x Outgoing Request Threads
		// 1x Config Thread
		// Total 2 + 2(N - 1)^2 threads

		// Calculate (N - 1)^2
		double nodeCount = Math.pow(configs.size() - 1f, 2);
		int threadCount = (int) (2 + (2 * nodeCount));

		// Initialise the listener
		listener = new PaxosListener(localConfig, threadCount);

		// Start the config thread
		listener.startConfigThread(connectionInfo);

		// Return initialisation success
		return true;
	}


	/**
	 * Start the paxos algorithm
	 */
	public static void start() {
		// If the listener does not exist
		if (listener == null) {
			logger.error("Cannot start the PAXOS algorithm as the listener has not been initialised");
			logger.error("Call `PaxosAlgorithm.init(networkConfig)` to initialise the listener");
			return;
		}

		// Start listening for incoming requests
		boolean startedListening = listener.startListening();

		// If the listener has not started listening
		if (!startedListening) {
			logger.error("Cannot start PAXOS algorithm as the listener has not started");
			return;
		}

		// Start accepting connections
		boolean acceptingConnections = listener.startAcceptingConnections();

		// If the listener is not accepting connections
		if (!acceptingConnections) {
			logger.error("Cannot start PAXOS algorithm as the listener is not accepting incoming connections");
		}
	}


	/**
	 * Cleanup datastructures used in the PAXOS algorithm
	 */
	public static void cleanup() {
		// If the listener exists
		if (listener != null) {
			// Shutdown the listener
			boolean shutdown = listener.shutdown();

			// If the listener could not be shutdown
			if (!shutdown) {
				logger.warn("PAXOS listener was not shutdown");
			}
		}
	}




	/**
	 * Get the PAXOS config
	 */
	public static @Nullable PaxosNetworkConfig getConfig() {
		return paxosConfig;
	}


	/**
	 * Get the thread pool from the PAXOS listener
	 */
	public static @Nullable PaxosThreadPool getThreadPool() {
		// If the listener does not exist
		if (listener == null) {
			logger.error("PAXOS listener is not running");
			return null;
		}

		return listener.getThreadPool();
	}
}