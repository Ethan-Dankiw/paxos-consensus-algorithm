package net.ethandankiw.nodes.server;

import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.parser.config.ConfigParser;
import net.ethandankiw.core.utils.UuidUtils;
import net.ethandankiw.data.records.ConnectionInfo;

public class ServerConfigManager {

	public static final Logger logger = LoggerFactory.getLogger(ServerConfigManager.class);

	// Store the Display Name of this server
	private static final String DISPLAY_NAME = "NameServer";

	// Store the UUID of this server
	private static final UUID uuid = UuidUtils.generate();

	// Store the network config
	private static @Nullable List<ConnectionInfo> networkConfig;

	// Store the server config
	private static @Nullable ConnectionInfo serverConfig;


	private ServerConfigManager() {
	}


	/**
	 * Initialise the config manager with the network and server config
	 *
	 * @return boolean for if both config files were parsed successfully
	 */
	public static boolean init() {
		// Initialise the configuration parser
		boolean initialised = ConfigParser.init();

		// If configuration parser could not be initialised
		if (!initialised) {
			logger.error("Unable to initialise the file reader for parsing configuration files");
			return false;
		}

		// Initialise the server config from disk
		boolean initServer = initServerConfig();

		// If the configuration files could not be parsed
		if (!initServer) {
			logger.error("Unable to initialise the server config");
			return false;
		}

		// Initialise the network config from disk
		boolean initNetwork = initNetworkConfig();

		// If the configuration files could not be parsed
		if (!initNetwork) {
			logger.error("Unable to initialise the network config");
			return false;
		}

		// Get the expected number of clients that should connect to the server
		Integer expectedClients = ServerConfigManager.getExpectedClients();

		// If the expected number of clients is null
		if (expectedClients == null || expectedClients <= 0) {
			logger.error("Unable to initialise connection handler, as there is no expected number of clients");
			return false;
		}

		// Initialise the client connection handler with the expected number of clients
		ServerConnectionHandler.initClientCount(expectedClients);

		// Return that both config files have been parsed
		return true;
	}


	/**
	 * Read the server configuration file from disk, and parse them into a publicKey-value map
	 * <p></p>
	 * The map has the name as the publicKey, and host + port map entry as the value
	 *
	 * @return boolean for if both config files were initialised
	 */
	private static boolean initServerConfig() {
		// Parse the server connection config
		serverConfig = ConfigParser.parseServerConfig();

		// If the server config could not be parsed
		if (serverConfig == null) {
			logger.error("NameServer config could not be parsed");
			return false;
		}

		// Log the parsing of the network config
		logger.trace("NameServer config has been parsed");

		// Return that the config files were parsed
		return true;
	}


	/**
	 * Read the network configuration file from disk, and parse them into a publicKey-value map
	 * <p></p>
	 * The map has the name as the publicKey, and host + port map entry as the value
	 *
	 * @return boolean for if both config files were initialised
	 */
	private static boolean initNetworkConfig() {
		// Parse the network connection information
		networkConfig = ConfigParser.parseNetworkConfig();

		// If the network config could not be parsed
		if (networkConfig == null) {
			logger.error("Network config could not be parsed");
			return false;
		}

		// Log the parsing of the network config
		logger.trace("Network config has been parsed");

		// Calculate the number of expected nodes that should make a connection to the server
		Integer expectedConnections = getExpectedClients();

		// If the expected connections could not be retrieved
		if (expectedConnections == null) {
			logger.error("Unable to retrieve the expected number of clients from the network config");
			return false;
		}

		// If there are not enough nodes in the network
		if (expectedConnections < 2) {
			logger.error("Not enough nodes present in the network to form a communication channel");
			return false;
		}

		// Print the number of nodes that should make a connection to the server before starting PAXOS algorithm
		logger.info("Network config parsed, expecting {} nodes to connect", expectedConnections);

		// Return that the config files were parsed
		return true;
	}


	/**
	 * Get the host and port connection info
	 *
	 * @return the config value (host + port)
	 */
	public static @Nullable ConnectionInfo getServerConnectionInfo() {
		// If the server config does not exist
		if (serverConfig == null) {
			logger.warn("Unable to get value from the server config, as the config does not exist");
			return null;
		}

		// If it does exist, get the value from the config
		return serverConfig;
	}


	/**
	 * Get the entire network config map
	 */
	public static @Nullable List<ConnectionInfo> getNetworkConnectionInfo() {
		return networkConfig;
	}


	/**
	 * Get the expected number of clients that should connect to the server
	 *
	 * @return the expected number of clients
	 */
	public static @Nullable Integer getExpectedClients() {
		// If the network config does not exist
		if (networkConfig == null) {
			logger.warn("Unable to get expected clients from the network config, as the config does not exist");
			return null;
		}

		// Return the number of expected clients
		return networkConfig.size();
	}


	/**
	 * Get the display name of this server
	 *
	 * @return the display name
	 */
	public static String getDisplayName() {
		return DISPLAY_NAME;
	}


	/**
	 * Get the UUID of this server
	 *
	 * @return the UUID
	 */
	public static UUID getUuid() {
		return uuid;
	}
}
