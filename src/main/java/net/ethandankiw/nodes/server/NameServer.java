package net.ethandankiw.nodes.server;

import java.security.PublicKey;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.crypto.KeyManager;
import net.ethandankiw.core.messaging.MessageHandler;
import net.ethandankiw.core.messaging.MessageSecurity;
import net.ethandankiw.data.enums.ExitCodes;
import net.ethandankiw.data.messages.handshake.NetworkConfigMessage;
import net.ethandankiw.data.records.client.ClientConnection;
import net.ethandankiw.data.records.client.ClientNetworkConfig;
import net.ethandankiw.data.records.connection.ConnectionInfo;
import net.ethandankiw.nodes.config.ServerConfigParser;
import net.ethandankiw.nodes.server.manager.ServerConfigManager;
import net.ethandankiw.nodes.server.store.ServerRegistryStore;
import net.ethandankiw.nodes.server.threads.ServerHeartbeatThread;
import net.ethandankiw.nodes.server.threads.ServerRegisterThread;
import net.ethandankiw.nodes.server.threads.ServerThreadManager;

@SuppressWarnings({ "java:S2095", "java:S2583" })
public class NameServer {

	// Store the server config manager
	public static final @NotNull ServerConfigManager configManager = new ServerConfigManager();

	// Store the server thread manager
	public static final @NotNull ServerThreadManager threadManager = new ServerThreadManager();

	// Simple SLF4J Logger
	private static final Logger logger = LoggerFactory.getLogger(NameServer.class);


	public static void main(String[] args) {
		// Log that keys are being generated
		logger.trace("Generating RSA keys...");

		// Generate RSA keys
		boolean generated = KeyManager.generateKeys();

		// If the keys could not be generated
		if (!generated) {
			logger.error("Unable to generate RSA keys for the NameServer");
			System.exit(ExitCodes.FAILED_INITIALISATION.ordinal());
		}

		// Log that the heartbeat thread is starting
		logger.debug("[{}] Starting client heartbeat thread...", configManager.getName());

		// Start the client heartbeat thread
		boolean heartbeatThread = ServerHeartbeatThread.start();

		// If the server heartbeat thread has not been started
		if (!heartbeatThread) {
			logger.error("Unable to start the client heartbeat thread");
			System.exit(ExitCodes.FAILED_THREAD_INITIALISATION.ordinal());
		}

		// Log that the heartbeat thread has started
		logger.info("[{}] Client heartbeat thread has started", configManager.getName());

		// Log that the registration thread is starting
		logger.debug("[{}] Starting client registration thread...", configManager.getName());

		// Start the client registration thread
		boolean registrationThread = ServerRegisterThread.start();

		// If the server register thread has not been started
		if (!registrationThread) {
			logger.error("Unable to start the client registration thread");
			System.exit(ExitCodes.FAILED_THREAD_INITIALISATION.ordinal());
		}

		// Log that the heartbeat thread has started
		logger.info("[{}] Client registration thread has started", configManager.getName());

		// Automatically shutdown the thread manager when it has no active tasks
		threadManager.autoShutdownOnTaskCompletion();

		// Wait for all clients to be registered
		ServerRegisterThread.awaitAllClientRegistrations();

		distributeNetworkConfig();
	}


	public static void distributeNetworkConfig() {
		// Get the network config
		List<ConnectionInfo> networkInfo = configManager.getNetworkConnectionInfo();

		// Get the list of clients from the registry
		List<ClientConnection> clientConnections = ServerRegistryStore.getClients();

		// Create a list of client network configs
		List<ClientNetworkConfig> networkConfigs = new ArrayList<>();

		// For each of the connected clients
		int idx = 0;
		for (ClientConnection client : clientConnections) {
			// Get the UUID and name of the client
			UUID uuid = client.uuid();
			String name = client.name();
			PublicKey key = client.publicKey();

			// Get the connection info for this client
			ConnectionInfo connection = networkInfo.get(idx++);
			String host = connection.host();
			Integer port = connection.port();

			// Add the new client config to the list of network configs
			networkConfigs.add(new ClientNetworkConfig(uuid, name, host, port, key));
		}

		// Get the UUID of the server
		UUID sender = configManager.getServerUuid();

		// Stringify the list of configs
		String configString = ClientNetworkConfig.stringifyList(networkConfigs);

		// For each of the connected clients
		for (ClientConnection client : clientConnections) {
			// Get the UUID of the receiver
			UUID receiver = client.uuid();

			// Create a new network config message
			NetworkConfigMessage message = new NetworkConfigMessage(sender, receiver);

			// Set the config string (full network topology) in the payload
			message.setConfig(configString);

			// Encrypt the message payload using the specific client's public key
			boolean encrypted = MessageSecurity.encryptPayload(message, client.publicKey());

			// If the message could not be encrypted
			if (!encrypted) {
				logger.warn("Unable to encrypt payload for network config for client {}", client.uuid());
				continue;
			}

			// Send the message to the client using its specific socket
			boolean sent = MessageHandler.sendMessage(message, client.socket());

			// If the message was not sent
			if (!sent) {
				logger.error("Unable to send the network config message to client: {} ({})", client.name(), client.uuid());
			} else {
				logger.info("Sent network config to client: {} ({})", client.name(), client.uuid());
			}
		}
	}
}