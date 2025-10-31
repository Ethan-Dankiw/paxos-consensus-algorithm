package net.ethandankiw.nodes.client.manager;

import java.security.PublicKey;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.messaging.MessageHandler;
import net.ethandankiw.data.messages.generic.GenericMessage;
import net.ethandankiw.data.messages.generic.GenericPaxosMessage;
import net.ethandankiw.data.messages.handshake.NetworkConfigMessage;
import net.ethandankiw.data.messages.heartbeat.HeartbeatRequest;
import net.ethandankiw.data.records.client.ClientNetworkConfig;
import net.ethandankiw.data.records.server.ServerConnection;
import net.ethandankiw.data.threads.ThreadPool;
import net.ethandankiw.nodes.client.CouncilMember;
import net.ethandankiw.nodes.client.config.NetworkConfigParser;
import net.ethandankiw.nodes.client.paxos.PaxosMessageHandler;
import net.ethandankiw.nodes.client.threads.ClientHeartbeatThread;

public class ClientMessageManager {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(ClientMessageManager.class);

	// Create a thread pool to asynchronously receive messages from the server
	private final @NotNull ThreadPool pool = new ThreadPool(getName(), 1);

	// Flag to control the message receiving loop
	private final @NotNull AtomicBoolean isRunning = new AtomicBoolean(true);


	/**
	 * Public Constructor
	 */
	public ClientMessageManager() {
		// Start receiving messages from the server
		pool.execute(() -> {
			// Wait for a connection to the server to be made
			CouncilMember.socketManager.awaitConnection();

			// Get the connection to the server
			ServerConnection connection = CouncilMember.socketManager.getConnection();

			// If the connection does not exist
			if (connection == null) {
				logger.error("Unable to get connection to the server");
				return;
			}

			// Get the public key of the server
			PublicKey key = connection.publicKey();

			while (isRunning.get()) {
				// Receive a message from the server
				GenericMessage message = MessageHandler.receiveMessage(connection.serverConnection(), key);

				// If the message does not exist
				if (message == null) {
					logger.error("Unable to receive message from the server");
					return;
				}

				// Handle the message
				handleMessage(connection, message);
			}
		});
	}

	/**
	 * Helper method to handle incoming message
	 */
	private void handleMessage(@NotNull ServerConnection connection, @NotNull GenericMessage message) {
		switch (message.getType()) {
			case HEARTBEAT_REQUEST: {
				// Handle the message on the heartbeat thread
				CouncilMember.threadManager.executeTask(() -> ClientHeartbeatThread.handleHeartbeatMessage(connection, (HeartbeatRequest) message));
				break;
			}
			case NETWORK_CONFIG: {
				// Get the raw config string from the message payload
				String rawConfig = ((NetworkConfigMessage) message).getRawConfig();

				// If the config does not exist
				if (rawConfig == null) {
					logger.error("Unable to receive network config from the server");
					return;
				}

				// Parse the network config string into a list
				List<ClientNetworkConfig> config = NetworkConfigParser.parseNetworkConfig(rawConfig);

				// Store the network config in the config manager
				CouncilMember.configManager.setNetworkConfig(config);

				// Log that the network config has been processed
				logger.info("Received network config from the server");
				break;
			}
			case PAXOS_PREPARE, PAXOS_PROMISE, PAXOS_REJECT, PAXOS_ACCEPT, PAXOS_ACCEPTED, PAXOS_ANNOUNCE: {
				PaxosMessageHandler.handleMessage(connection, (GenericPaxosMessage) message);
				break;
			}
			default: {
				logger.error("Unhandled message type: {}", message.getType());
				break;
			}
		}
	}

	/**
	 * Shutdown the message receiver thread gracefully. (NEW METHOD)
	 */
	public void shutdown() {
		// Set the running flag to false
		isRunning.set(false);

		// Shutdown the pool
		pool.shutdown();
	}


	/**
	 * Helper method for getting the name of the class
	 */
	public static @NotNull String getName() {
		return ClientMessageManager.class.getSimpleName();
	}
}