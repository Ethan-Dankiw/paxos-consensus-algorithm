package net.ethandankiw.nodes.server;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.crypto.KeyManager;
import net.ethandankiw.core.messaging.MessageSigner;
import net.ethandankiw.core.socket.ClientSocketUtils;
import net.ethandankiw.core.socket.ServerSocketUtils;
import net.ethandankiw.core.utils.UuidUtils;
import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.messages.NetworkConfigMessage;
import net.ethandankiw.data.records.ClientNetworkConfig;

@SuppressWarnings({ "java:S2095", "java:S2583" })
public class NameServer {

	private static final Logger logger = LoggerFactory.getLogger(NameServer.class);


	public static void main(String[] args) {

		// Initialise the server
		boolean initialised = ServerInitialiser.init();

		// If the server was not initialised
		if (!initialised) {
			logger.error("NameServer could not be initialised");
			return;
		}

		// Get the expected number of clients from the server config
		// Expected clients is guaranteed to be non-null and > 2 after config initialisation
		//		see initNetworkConfig() in ServerConfigManager for the logic behind this reasoning
		Integer expectedClients = ServerConfigManager.getExpectedClients();

		// If the expected number of clients is null
		if (expectedClients == null) {
			logger.error("Unable to retrieve the expected number of clients from the server config");
			return;
		}

		// Create the server using the host and port
		ServerSocket server = ServerSocketManager.startServer();

		// If the server socket doesn't exist
		if (server == null) {
			logger.error("Unable to start the server");
			return;
		}

		// Create a thread pool to handle all the clients
		ServerThreadPool threadPool = new ServerThreadPool(expectedClients);

		// Keep track of the number of connected clients
		int connectedClients = 0;

		try {
			// While the number of connected clients is less than the expected number of clients
			while (connectedClients < expectedClients) {
				// Accept a connection from a client
				Socket client = ServerSocketUtils.acceptConnection(server);

				// If the client connection does not exist
				if (client == null) {
					logger.error("Unable to accept client connection");
					break;
				}

				// Increment the number of connected clients
				connectedClients++;

				// Log the number of connected clients
				logger.info("Connected clients: {}/{}", connectedClients, expectedClients);

				// Accept a client connection on the server socket
				threadPool.handleClient(client);
			}
		} catch (Exception e) {
			logger.error("An error occurred while accepting client connections.", e);
		}

		// Wait for all clients to register
		ServerConnectionHandler.awaitClients();

		// Close the server socket
		ServerSocketManager.closeServer(server);

		// Shutdown the thread pool
		threadPool.shutdown();

		// Get the number of connected clients
		int clientConnections = ServerConnectionHandler.getClientCount();

		// If not all clients connected within the timeout duration
		if (clientConnections < expectedClients) {
			logger.error("Expected {} clients to connect", expectedClients);
			logger.error("Only {} clients actually connected", clientConnections);
			return;
		}

		// Log that all clients have connected
		logger.info("All expected clients have connected");

		// Get all the connected clients
		Map<UUID, Map.Entry<Socket, String>> clients = ServerConnectionHandler.getClients();

		// If no clients are connected
		if (clients.isEmpty()) {
			logger.error("Connected client information does not exist");
			return;
		}

		// Get the entire network config
		Map<String, Map.Entry<String, Integer>> networkConfig = ServerConfigManager.getNetworkConfig();

		// If the network config does not exist
		if (networkConfig == null) {
			logger.error("Unable to retrieve the network config");
			return;
		}

		// Create a list of connection info records [host, port] from the network config
		List<Map.Entry<String, Integer>> connectionInfoSlots = networkConfig.values().stream().toList();

		// Create a list of ClientNetworkConfig records from the network config
		List<ClientNetworkConfig> clientNetworkConfigs = new ArrayList<>();

		// Node Index
		int nodeIndex = 0;

		// For each connected client
		for (Map.Entry<UUID, Map.Entry<Socket, String>> clientEntry : clients.entrySet()) {
			// Get the client's UUID, socket, and public key
			UUID uuid = clientEntry.getKey();
			String key = clientEntry.getValue().getValue();

			// Get the connection info for this client
			Map.Entry<String, Integer> connectionInfo = connectionInfoSlots.get(nodeIndex);
			String host = connectionInfo.getKey();
			Integer port = connectionInfo.getValue();
			nodeIndex++;

			// Create a ClientNetworkConfig record for this client
			ClientNetworkConfig clientNetworkConfig = new ClientNetworkConfig(uuid.toString(), host, port, key);

			// Add the record to the list
			clientNetworkConfigs.add(clientNetworkConfig);
		}

		// Log that the client network configs have been created
		logger.trace("Generated canonical config for {} network members.", clientNetworkConfigs.size());

		// Generate a UUID for the NameServer
		UUID serverUuid = UuidUtils.generate();

		// For each connected client
		for (Map.Entry<UUID, Map.Entry<Socket, String>> clientEntry : clients.entrySet()) {
			// Log that a network config message is being sent
			logger.debug("Generating network config for client: {}", clientEntry.getKey());

			// Get the client's UUID, socket, and public key
			UUID uuid = clientEntry.getKey();
			Socket client = clientEntry.getValue().getKey();
			String key = clientEntry.getValue().getValue();

			// Generate a NetworkConfigMessage
			NetworkConfigMessage message = new NetworkConfigMessage(MessageType.NETWORK_CONFIG, serverUuid);

			// Encrypt the uuid and config using the client's public key
			String encryptedUuid = KeyManager.encrypt(key, uuid.toString());
			String encryptedConfig = KeyManager.encrypt(key, ClientNetworkConfig.stringifyList(clientNetworkConfigs));

			// If either the encrypted uuid or config do not exist
			if (encryptedUuid == null || encryptedConfig == null) {
				logger.error("Unable to encrypt the network config message for client: {}", uuid);
				closeAllClients();
				return;
			}

			// Store the UUID of the receiver in the message
			message.setReceiverUuid(encryptedUuid);

			// Store the network config in the message
			message.setConfig(encryptedConfig);

			// Sign and send the message
			boolean sent = MessageSigner.signAndSendMessage(message, client);

			// If the message was not sent
			if (!sent) {
				logger.error("Unable to send the network config message to client: {}", uuid);
				closeAllClients();
				return;
			}

			// Log that the message was sent
			logger.info("Sent network config to client: {}", uuid);

			// Close the client connection
			boolean closed = ClientSocketUtils.closeConnection(client);

			// If the close attempt was not successful
			if (!closed) {
				logger.error("Unable to close server-side client connection for client: {}", uuid);
			}
		}
	}


	/**
	 * Helper method to close all client sockets and clear the client map.
	 */
	private static void closeAllClients() {
		// Close all persistent client connections
		for (Socket client : ServerConnectionHandler.getClientSockets()) {
			// Attempt to close the server-side client socket
			boolean closed = ClientSocketUtils.closeConnection(client);

			// If the close attempt was not successful
			if (!closed) {
				logger.error("Unable to close server-side client connection");
			}
		}

		// Clear the map
		ServerConnectionHandler.clearClients();
	}
}