package net.ethandankiw.nodes.client;

import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.socket.ClientSocketUtils;
import net.ethandankiw.core.utils.UuidUtils;
import net.ethandankiw.data.records.ClientNetworkConfig;
import net.ethandankiw.data.records.ServerConnection;
import net.ethandankiw.nodes.client.algorithm.PaxosAlgorithm;
import net.ethandankiw.nodes.key.ClientKeyExchange;

@SuppressWarnings({ "java:S2095", "java:S2583" })
public class CouncilMember {

	public static final Logger logger = LoggerFactory.getLogger(CouncilMember.class);

	// Store the display name of the council member
	// TODO: Change the name dependent on the argument specified in the Assignment 03 - PAXOS specification
	private static final String DISPLAY_NAME = "CouncilMember";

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
		ServerConnection connectionInfo = ClientKeyExchange.performHandshake(connection, UuidUtils.generate(), DISPLAY_NAME);

		// If the handshake was not successful
		if (connectionInfo == null) {
			logger.error("Unable to perform public key handshake with server");
			closeServerConnection(connection);
			return;
		}

		// Store the connection information
		serverConnection = connectionInfo;

		// Receive the network config from the server
		boolean received = ClientConfigManager.receiveNetworkConfig(connectionInfo, connection);

		// If the network config was not received
		if (!received) {
			logger.error("Unable to receive network config");
			closeServerConnection(connection);
			return;
		}

		// Get the network config from the config manager
		List<ClientNetworkConfig> configs = ClientConfigManager.getNetworkConfigs();

		// If the list of configs does not exist
		if (configs == null || configs.isEmpty()) {
			logger.error("Received network config, but does not exist in the config manager");
			closeServerConnection(connection);
			return;
		}

		// Get the uuid of this council member
		final UUID localUuid = ClientConfigManager.getNetworkUuid();

		// Define the configs for this member and the other members
		ClientNetworkConfig localMember = null;
		List<ClientNetworkConfig> otherMembers = new ArrayList<>();

		// Separate the local config from the other client configs
		for (ClientNetworkConfig config : configs) {
			// If the config uuid matches the local uuid
			if (config.uuid().equals(localUuid)) {
				localMember = config;
				continue;
			}

			// Otherwise, add the other members to the relevant array
			otherMembers.add(config);
		}

		// Print the header for the network config info
		logger.trace("Network Configuration");
		logger.trace("This member");

		// Print This member
		if (localMember != null) {
			logger.trace("\t {} ({}) located at {}:{}", localMember.name(), localMember.uuid(), localMember.host(),
					localMember.port());
		} else {
			logger.warn("Could not find configuration for local member: {}", localUuid);
		}

		// Print the other council member's network config
		logger.trace("{}", otherMembers.size() == 1 ? "Other member" : "Other members");
		for (ClientNetworkConfig config : otherMembers) {
			logger.trace("\t {} ({}) located at {}:{}", config.name(), config.uuid(), config.host(), config.port());
		}

		// Close the connection to the server
		closeServerConnection(connection);

		// Create an instance of the PAXOS algorithm
		PaxosAlgorithm algorithm = new PaxosAlgorithm(configs.size());

		// Initialise the algorithm
		algorithm.init(localMember, otherMembers);

		try {
			// Start the algorithm
			algorithm.start();
		} catch (Exception e) {
			logger.error("Error occurred while running the PAXOS algorithm", e);
		} finally {
			// Cleanup the algorithm data
			algorithm.cleanup();
		}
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
