package net.ethandankiw.nodes.client;

import java.io.InputStream;
import java.net.Socket;
import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.crypto.KeyManager;
import net.ethandankiw.core.messaging.MessageFactory;
import net.ethandankiw.core.messaging.MessageHandler;
import net.ethandankiw.core.messaging.MessageSecurity;
import net.ethandankiw.core.messaging.MessageVerifier;
import net.ethandankiw.core.parser.json.JsonParser;
import net.ethandankiw.core.socket.ClientSocketUtils;
import net.ethandankiw.core.socket.InputStreamUtils;
import net.ethandankiw.core.utils.UuidUtils;
import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.messages.NetworkConfigMessage;
import net.ethandankiw.data.messages.PublicKeyMessage;
import net.ethandankiw.data.records.ClientNetworkConfig;
import net.ethandankiw.data.records.ServerConnection;
import net.ethandankiw.nodes.key.ClientKeyExchange;

@SuppressWarnings({ "java:S2095", "java:S2583" })
public class CouncilMember {

	public static final Logger logger = LoggerFactory.getLogger(CouncilMember.class);

	// Store the display name of the council member
	// TODO: Change the name dependent on the argument specified in the Assignment 03 - PAXOS specification
	private static final String DISPLAY_NAME = "CouncilMember";

	// Generate a unique identifier for the council member
	private static final UUID uuid = UuidUtils.generate();

	// Connection information for the server
	private static @Nullable ServerConnection serverConnection;


	public static void main(String[] args) {
		// Initialise the client
		boolean initialised = ClientInitialiser.init();

		// If the client could not be initialised
		if (!initialised) {
			logger.error("Client could not be initialised");
			return;
		}

		// Get the host and port from the server's connection info
		String host = ClientConfigManager.getServerHost();
		Integer port = ClientConfigManager.getServerPort();

		// Make a connection to the server
		Socket connection = createServerConnection(host, port);

		// If there is no connection to the server
		if (connection == null) {
			logger.error("Unable to make a connection to the server");
			return;
		}

		// Perform public key handshake with the server
		ServerConnection connectionInfo = ClientKeyExchange.performHandshake(connection, uuid, DISPLAY_NAME);

		// If the handshake was not successful
		if (connectionInfo == null) {
			logger.error("Unable to perform public key handshake with server");
			closeServerConnection(connection);
			return;
		}

		// Store the connection information
		serverConnection = connectionInfo;

		// Receive the network config from the server
		NetworkConfigMessage configMessage = NetworkConfigReceiver.receiveNetworkConfig(connectionInfo, connection);

		// If the network config does not exist
		if (configMessage == null) {
			logger.error("Network config message does not exist");
			closeServerConnection(connection);
			return;
		}

		// Get the network config string from the config message
		String networkConfig = configMessage.getRawConfig();

		// If the config message does not contain the network config
		if (networkConfig == null) {
			logger.error("Network config message does not contains the network config");
			closeServerConnection(connection);
			return;
		}

		// Parse the config message into a list of client network configs
		List<ClientNetworkConfig> configs = NetworkConfigParser.parseNetworkConfig(networkConfig);

		// If the list of configs could not be parsed
		if (configs == null) {
			logger.error("Network config could not be parsed into client network configs");
			closeServerConnection(connection);
			return;
		}

		// Load the network config into the config manager
		ClientConfigManager.loadNetworkConfigs(configs);

		// Print the nodes in the network
		logger.debug("Network Configuration");
		for (ClientNetworkConfig config : configs) {
			logger.trace("{}, {}:{}", config.uuid(), config.host(), config.port());
		}

		// Close the connection to the server
		closeServerConnection(connection);
	}


	private static void closeServerConnection(@NotNull Socket client) {
		// Attempt to close the client socket
		boolean closed = ClientSocketUtils.closeConnection(client);

		// If the close attempt was not successful
		if (!closed) {
			logger.error("Unable to close client socket");
		}
	}


	private static @Nullable Socket createServerConnection(@Nullable String host, @Nullable Integer port) {
		// If the host is invalid
		if (host == null) {
			logger.error("Cannot create connection to the server as there is no associated host");
			return null;
		}

		// If the port is invalid
		if (port == null) {
			logger.error("Cannot create connection to the server as there is no associated port");
			return null;
		}

		// Create and return a server socket
		return ClientSocketUtils.createSocket(host, port);
	}

}
