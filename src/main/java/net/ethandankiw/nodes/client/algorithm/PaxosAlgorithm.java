package net.ethandankiw.nodes.client.algorithm;
import java.util.List;

import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.records.ClientNetworkConfig;

public class PaxosAlgorithm {

	public static final Logger logger = LoggerFactory.getLogger(PaxosAlgorithm.class);

	// Store the number of nodes present in the network
	private final int nodeCount;

	// Store the listener
	private @Nullable PaxosListener listener;

	// Store the network config for other nodes in the network
	private @Nullable List<ClientNetworkConfig> otherConfigs;

	/**
	 * Public constructor that takes in the number of nodes in the PAXOS network
	 *
	 * @param nodeCount the number of nodes in the network
	 */
	public PaxosAlgorithm(int nodeCount) {
		this.nodeCount = nodeCount;
	}

	/**
	 * Initialise the listener for incoming requests
	 *
	 * @param thisConfig client network config for the current client
	 */
	public void init(ClientNetworkConfig thisConfig, List<ClientNetworkConfig> otherConfigs) {
		// Create the listener
		listener = new PaxosListener(thisConfig);

		// Store the network configs for other nodes in the network
		this.otherConfigs = otherConfigs;
	}

	/**
	 * Start the paxos algorithm
	 */
	public void start() {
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
	public void cleanup() {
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
}
