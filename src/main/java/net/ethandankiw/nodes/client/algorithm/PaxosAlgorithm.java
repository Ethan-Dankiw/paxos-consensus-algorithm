package net.ethandankiw.nodes.client.algorithm;

import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.records.ClientNetworkConfig;
import net.ethandankiw.data.records.PaxosNetworkConfig;

public class PaxosAlgorithm {

	public static final Logger logger = LoggerFactory.getLogger(PaxosAlgorithm.class);

	// UUID of the local client
	private final @NotNull UUID localUuid;

	// Store the listener
	private @Nullable PaxosListener listener;

	// Store the PAXOS config
	private final @NotNull PaxosNetworkConfig paxosConfig;


	/**
	 * Public constructor that takes in the number of nodes in the PAXOS network
	 *
	 * @param uuid uuid of the local client
	 */
	public PaxosAlgorithm(@NotNull UUID uuid, @NotNull List<ClientNetworkConfig> configs) {
		// Store the local UUID
		localUuid = uuid;

		// Store the PAXOS config
		paxosConfig = new PaxosNetworkConfig(configs);

		// Get the network config for the local client
		ClientNetworkConfig localConfig = paxosConfig.getLocalConfig(uuid);

		// If the local config does not exist
		if (localConfig == null) {
			logger.error("Local network config does not exist for the provided UUID");
			return;
		}

		// Initialise the listener
		listener = new PaxosListener(localConfig, configs.size());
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
