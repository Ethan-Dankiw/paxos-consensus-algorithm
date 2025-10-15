package net.ethandankiw.nodes.server;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.messaging.MessageHandler;
import net.ethandankiw.core.messaging.MessageSecurity;
import net.ethandankiw.core.socket.ClientSocketUtils;
import net.ethandankiw.core.socket.ServerSocketUtils;
import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.messages.NetworkConfigMessage;
import net.ethandankiw.data.records.ClientConnection;
import net.ethandankiw.data.records.ClientNetworkConfig;
import net.ethandankiw.data.records.ConnectionInfo;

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

		// Accept client connections on the server socket until the expected number of clients have connected
		// Or, the timeout duration has been reached
		acceptClientConnections(server, expectedClients);

		// Format a list of ClientNetworkConfig records from the connected clients and network config
		List<ClientNetworkConfig> clientNetworkConfigs = formatClientNetworkConfig();

		// If the client network config does not exist
		if (clientNetworkConfigs == null) {
			logger.error("Unable to format the client network configs");
			closeAllClients();
			return;
		}

		// Log that the client network configs have been created
		logger.trace("");
		logger.trace("Generated network config for {} clients", clientNetworkConfigs.size());

		// Stringify the client network config
		String configString = ClientNetworkConfig.stringifyList(clientNetworkConfigs);

		// Get the list of client sockets
		List<Socket> clientSockets = ServerConnectionHandler.getClientSockets();
		int clientCount = clientSockets.size();

		// Index into the client network configs
		int idx = 0;

		// For each of the client sockets
		for (Socket clientSocket : clientSockets) {
			// Get a config from the list
			ClientNetworkConfig config = clientNetworkConfigs.get(idx++);

			// Log that a network config message is being sent
			logger.debug("");
			logger.debug("Generating network config for client {}/{}: {}", idx, clientCount, config.uuid());

			// Get the client's UUID, socket, and public key
			UUID uuid = config.uuid();
			String publicKey = config.publicKey();

			// Generate a NetworkConfigMessage
			NetworkConfigMessage message = new NetworkConfigMessage(MessageType.NETWORK_CONFIG, ServerConfigManager.getUuid());

			// Store the uuid and network config in the message payload
			message.setReceiverUuid(uuid.toString());
			message.setConfig(configString);

			// Encrypt the message payload using the client's public key
			boolean encrypted = MessageSecurity.encryptPayload(message, publicKey);

			// If the message could not be encrypted
			if (!encrypted) {
				logger.error("Unable to encrypt the network config message for client: {}", uuid);
				closeAllClients();
				return;
			}

			// Sign and send the message
			boolean messageSent = MessageHandler.sendMessage(message, clientSocket);

			// If the message was not sent
			if (!messageSent) {
				logger.error("Unable to send the network config message to client: {}", uuid);
				closeAllClients();
				return;
			}

			// Log that the message was sent
			logger.info("Sent network config to client: {}", uuid);

			// Close the client connection
			boolean closed = ClientSocketUtils.closeConnection(clientSocket);

			// If the close attempt was not successful
			if (!closed) {
				logger.error("Unable to close server-side client connection for client: {}", uuid);
			}
		}
	}


	/**
	 * Format a list of ClientNetworkConfig records from the connected clients and network config
	 *
	 * @return list of ClientNetworkConfig records for each connected client, or null if formatting failed
	 */
	private static @Nullable List<ClientNetworkConfig> formatClientNetworkConfig() {
		// Get all the connected clients
		List<ClientConnection> clients = ServerConnectionHandler.getClients();

		// If no clients are connected
		if (clients.isEmpty()) {
			logger.error("Connected client information does not exist");
			return null;
		}

		// Get the entire network config
		List<ConnectionInfo> connectionInfo = ServerConfigManager.getNetworkConnectionInfo();

		// If the network config does not exist
		if (connectionInfo == null) {
			logger.error("Unable to retrieve the network config");
			return null;
		}

		// Parse a list of ClientNetworkConfig records from the network connection info
		return parseClientNetworkInfo(clients, connectionInfo);
	}


	/**
	 * Parse a list of ClientNetworkConfig records from the connected clients and network config
	 *
	 * @param clients List of connected clients
	 * @param connectionInfo List of connection info from the network config
	 * @return List of ClientNetworkConfig records
	 */
	private static @NotNull List<ClientNetworkConfig> parseClientNetworkInfo(List<ClientConnection> clients, List<ConnectionInfo> connectionInfo) {
		// Create a list of client network config records
		List<ClientNetworkConfig> clientNetworkConfigs = new ArrayList<>();

		// Node Index
		int nodeIndex = 0;

		// For each of the clients
		for (ClientConnection client : clients) {
			// Get the client's UUID, socket, and public key
			UUID uuid = client.uuid();
			String name = client.name();
			String key = client.publicKey();

			// Get the connection info for this client
			ConnectionInfo info = connectionInfo.get(nodeIndex);
			String host = info.host();
			Integer port = info.port();
			nodeIndex++;

			// Create a ClientNetworkConfig record for this client
			ClientNetworkConfig clientNetworkConfig = new ClientNetworkConfig(uuid, name, host, port, key);

			// Add the record to the list
			clientNetworkConfigs.add(clientNetworkConfig);
		}

		// Return the list of ClientNetworkConfig records
		return clientNetworkConfigs;
	}


	/**
	 * Accept client connections on the server socket until the expected number of clients have connected
	 *
	 * @param server the server socket
	 * @param expectedClients the expected number of clients to connect
	 */
	private static void acceptClientConnections(@NotNull ServerSocket server, @NotNull Integer expectedClients) {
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
				logger.info("");
				logger.info("Connected clients: {}/{}", connectedClients, expectedClients);

				// Accept a client connection on the server socket
				threadPool.acceptClientConnection(client);
			}
		} catch (Exception e) {
			logger.error("An error occurred while accepting client connections.", e);
		}

		// Wait for all clients to register
		ServerConnectionHandler.awaitClients();

		// If not all clients connected within the timeout duration
		if (connectedClients < expectedClients) {
			logger.error("Expected {} clients to connect", expectedClients);
			logger.error("Only {} clients actually connected", connectedClients);

			// Close the server socket
			ServerSocketManager.closeServer(server);

			// Shutdown the thread pool
			threadPool.shutdown();
			return;
		}

		// Log that all clients have connected
		logger.info("");
		logger.info("All expected clients have connected");

		// Close the server socket
		ServerSocketManager.closeServer(server);

		// Shutdown the thread pool
		threadPool.shutdown();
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