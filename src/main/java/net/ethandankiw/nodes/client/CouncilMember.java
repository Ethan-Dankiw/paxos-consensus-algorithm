package net.ethandankiw.nodes.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.util.Arrays;
import java.util.List;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.crypto.KeyManager;
import net.ethandankiw.core.socket.ClientSocketUtils;
import net.ethandankiw.data.enums.ExitCodes;
import net.ethandankiw.data.enums.NetworkProfile;
import net.ethandankiw.data.records.client.ClientNetworkConfig;
import net.ethandankiw.data.records.server.ServerConnection;
import net.ethandankiw.nodes.client.manager.ClientConfigManager;
import net.ethandankiw.nodes.client.manager.ClientMessageManager;
import net.ethandankiw.nodes.client.manager.ClientSocketManager;
import net.ethandankiw.nodes.client.paxos.PaxosAlgorithm;
import net.ethandankiw.nodes.client.threads.ClientCommandThread;
import net.ethandankiw.nodes.client.threads.ClientHeartbeatThread;
import net.ethandankiw.nodes.client.threads.ClientThreadManager;
import net.ethandankiw.nodes.client.threads.PaxosListenerThread;

@SuppressWarnings({ "java:S2095", "java:S2583" })
public class CouncilMember {

	public static final Logger logger = LoggerFactory.getLogger(CouncilMember.class);

	// Store the client config manager
	public static final @NotNull ClientConfigManager configManager = new ClientConfigManager();

	// Store the client socket manager
	public static final @NotNull ClientSocketManager socketManager = new ClientSocketManager(configManager.getServerConnectionInfo());

	// Store the client thread manager
	public static final @NotNull ClientThreadManager threadManager = new ClientThreadManager();

	// Store the client message manager
	public static final @NotNull ClientMessageManager messageManager = new ClientMessageManager();


	public static void main(String[] args) {
		// Register a shutdown hook that terminates all threads on CouncilMember exit
		registerThreadShutdownHook();

		String argString = Arrays.stream(args).reduce("", (a, b) -> a + b);

		// If not all arguments are provided
		if (args.length != 3) {
			logger.error("Incorrect number of arguments.");
			logger.error("[CLIENT NAME] --profile [NETWORK PROFILE]");
			logger.error("But was provided, {}", argString);
			System.exit(ExitCodes.FAILED_INITIALISATION.ordinal());
		}

		// Get the first and third string from args
		String name = args[0];
		NetworkProfile profile = NetworkProfile.valueOf(args[2].toUpperCase());

		// Store the name and profile in the config manager
		configManager.setName(name);
		configManager.setNetworkProfile(profile);

		// Log that keys are being generated
		logger.trace("Generating RSA keys...");

		// Generate RSA keys
		boolean generated = KeyManager.generateKeys();

		// If the keys could not be generated
		if (!generated) {
			logger.error("Unable to generate RSA keys for the NameServer");
			System.exit(ExitCodes.FAILED_INITIALISATION.ordinal());
		}

		// Make a connection to the server
		ServerConnection connection = socketManager.connectToServer();

		// If the connection does not exist
		if (connection == null) {
			logger.error("Unable to make a connection to the server");
			System.exit(ExitCodes.FAILED_CONNECTION.ordinal());
		}

		// Register a hook into the JVM that closes connection to the server if the process exists
		registerConnectionShutdownHook(connection.serverConnection());

		// Wait for the network config to be received
		configManager.awaitNetworkConfig();

		// Get the network config from the config manager
		List<ClientNetworkConfig> clientConfigs = configManager.getNetworkConfigs();

		// If the list of configs does not exist
		if (clientConfigs == null || clientConfigs.isEmpty()) {
			logger.error("Received network config, but does not exist in the config manager");
			closeServerConnection(connection.serverConnection());
			System.exit(ExitCodes.FAILED_INITIALISATION.ordinal());
		}

		// Initialise the PAXOS algorithm
		boolean paxosInitialised = PaxosAlgorithm.init(clientConfigs);

		// If paxos could not be initialised
		if (!paxosInitialised) {
			logger.error("PAXOS algorithm could not be initialised");
			closeServerConnection(connection.serverConnection());
			System.exit(ExitCodes.FAILED_INITIALISATION.ordinal());
		}

		// Create an input stream reader for the terminal stdin
		InputStreamReader reader = new InputStreamReader(System.in);

		// Get a buffered reader
		BufferedReader in = new BufferedReader(reader);

		// Start the command listener thread
		threadManager.executeTask(() -> {
			ClientCommandThread.startListening(in);

			try {
				// Close the input stream and buffered reader
				reader.close();
				in.close();
			} catch (IOException _) {
				logger.error("Unable to close the input stream and buffered reader");
			}
		});

		// Start the PAXOS listener thread
		threadManager.executeTask(PaxosListenerThread::startListening);

		//		// Receive network config from the server
		//		boolean received = configManager.receiveNetworkConfig(connectionInfo);
		//
		//		// If the network config could not be received
		//		if (!received) {
		//			logger.error("Unable to receive connection info from the server");
		//			closeServerConnection(connection);
		//			return;
		//		}

		//		// Initialise the client
		//		boolean initialised = ClientInitialiserOld.init();
		//
		//		// If the client could not be initialised
		//		if (!initialised) {
		//			logger.error("Client could not be initialised");
		//			return;
		//		}
		//
		//		// Get the host and port from the server's connection info
		//		String host = ClientConfigManagerOld.getServerHost();
		//		Integer port = ClientConfigManagerOld.getServerPort();
		//
		//		// Make a connection to the server
		//		Socket serverConnection = createServerConnection(host, port);
		//
		//		// If there is no connection to the server
		//		if (serverConnection == null) {
		//			logger.error("Unable to make a connection to the server");
		//			return;
		//		}
		//
		//		// Register a hook into the JVM that closes connection to the server if the process exists
		//		registerShutdownHook(serverConnection);
		//
		//		// Perform public key handshake with the server
		//		ServerConnection connectionInfo = ClientKeyHandshake.performHandshake(serverConnection, UuidUtils.generate(), DISPLAY_NAME);
		//
		//		// If the handshake was not successful
		//		if (connectionInfo == null) {
		//			logger.error("Unable to perform public key handshake with server");
		//			closeServerConnection(serverConnection);
		//			return;
		//		}
		//
		//		// Receive the network config from the server
		//		boolean received = ClientConfigManagerOld.receiveNetworkConfig(connectionInfo);
		//
		//		// If the network config was not received
		//		if (!received) {
		//			logger.error("Unable to receive network config");
		//			closeServerConnection(serverConnection);
		//			return;
		//		}
		//
		//		// Get the network config from the config manager
		//		List<ClientNetworkConfig> clientConfigs = ClientConfigManagerOld.getNetworkConfigs();
		//
		//		// If the list of configs does not exist
		//		if (clientConfigs == null || clientConfigs.isEmpty()) {
		//			logger.error("Received network config, but does not exist in the config manager");
		//			closeServerConnection(serverConnection);
		//			return;
		//		}
		//
		//		// Get the uuid of this council member
		//		final UUID localUuid = ClientConfigManagerOld.getNetworkUuid();
		//
		//		// Define the configs for this member and the other members
		//		ClientNetworkConfig localMember = null;
		//		List<ClientNetworkConfig> otherMembers = new ArrayList<>();
		//
		//		// Separate the local config from the other client configs
		//		for (ClientNetworkConfig config : clientConfigs) {
		//			// If the config uuid matches the local uuid
		//			if (config.uuid().equals(localUuid)) {
		//				localMember = config;
		//				continue;
		//			}
		//
		//			// Otherwise, add the other members to the relevant array
		//			otherMembers.add(config);
		//		}
		//
		//		// Print the header for the network config info
		//		logger.trace("Network Configuration");
		//		logger.trace("This member");
		//
		//		// Print This member
		//		if (localMember != null) {
		//			logger.trace("\t {} ({}) located at {}:{}", localMember.name(), localMember.uuid(), localMember.host(), localMember.port());
		//		} else {
		//			logger.warn("Could not find configuration for local member: {}", localUuid);
		//		}
		//
		//		// Print the other council member's network config
		//		logger.trace("{}", otherMembers.size() == 1 ? "Other member" : "Other members");
		//		for (ClientNetworkConfig config : otherMembers) {
		//			logger.trace("\t {} ({}) located at {}:{}", config.name(), config.uuid(), config.host(), config.port());
		//		}
		//
		//		// Initialise the PAXOS algorithm
		//		boolean paxosInitialised = PaxosAlgorithm.init(clientConfigs, connectionInfo);
		//
		//		// If paxos could not be initialised
		//		if (!paxosInitialised) {
		//			logger.error("PAXOS algorithm could not be initialised");
		//			closeServerConnection(serverConnection);
		//			return;
		//		}
		//
		//		try {
		//			// Start the algorithm
		//			PaxosAlgorithm.start();
		//		} catch (Exception e) {
		//			logger.error("Error occurred while running the PAXOS algorithm", e);
		//		}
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


	/**
	 * Close the connection to the server when the CouncilMember exits
	 *
	 * @param connection the connection to the server
	 */
	public static void registerConnectionShutdownHook(@NotNull Socket connection) {
		// Install a shutdown hook that terminates a connection to the server
		Runtime.getRuntime().addShutdownHook(new Thread(() -> {
			// Log that the processing exiting
			logger.info("CouncilMember exiting, closing connection to the server");

			// Close the connection to the server
			closeServerConnection(connection);
		}));
	}


	/**
	 * Close the thread pool on shutdown
	 */
	public static void registerThreadShutdownHook() {
		// Install a shutdown hook that terminates the thread managers thread pool
		Runtime.getRuntime().addShutdownHook(new Thread(() -> {
			// Log that the thread manager is being shutdown
			logger.info("CouncilMember exiting, shutting down threads");

			// Shutdown the command thread
			ClientCommandThread.shutdown();
			logger.info("Command thread shut down");

			// Shutdown the message manager
			messageManager.shutdown();
			logger.info("Message Manager shut down");

			// Shutdown the heartbeat thread
			ClientHeartbeatThread.shutdown();
			logger.info("Client heartbeat thread shut down");

			// Shutdown the paxos thread
			PaxosAlgorithm.shutdown();
			logger.info("PAXOS algorithm shut down");

			// Close the thread manager's pool
			threadManager.shutdown();
			logger.info("Thread Manager shut down");
		}));
	}


	/**
	 * Helper function for getting the name of the class
	 */
	public static @NotNull String getName() {
		return CouncilMember.class.getSimpleName();
	}
}