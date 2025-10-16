package net.ethandankiw.nodes.client;

import java.net.Socket;
import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.parser.config.ConfigParser;
import net.ethandankiw.core.utils.UuidUtils;
import net.ethandankiw.data.messages.NetworkConfigMessage;
import net.ethandankiw.data.records.ClientNetworkConfig;
import net.ethandankiw.data.records.ConnectionInfo;
import net.ethandankiw.data.records.ServerConnection;

public class ClientConfigManager {

	public static final Logger logger = LoggerFactory.getLogger(ClientConfigManager.class);

	private static @Nullable ConnectionInfo serverConfig;

	private static @Nullable UUID networkUuid;

	private static @Nullable List<ClientNetworkConfig> networkConfigs;


	private ClientConfigManager() {
	}


	/**
	 * Initialise the config manager with the server config
	 *
	 * @return boolean for if the config file was parsed successfully
	 */
	public static boolean init() {

		// Initialise config utils
		boolean initialised = ConfigParser.init();

		// If config utils could not be initialised
		if (!initialised) {
			logger.error("Unable to initialise the file reader for parsing configuration files");
			return false;
		}

		// Parse the server connection config
		ConnectionInfo config = ConfigParser.parseServerConfig();

		// If the server config could not be parsed
		if (config == null) {
			logger.error("Connection config to the NameServer could not be parsed");
			return false;
		}

		// Store the server config
		serverConfig = config;

		// Return initialisation success
		return true;
	}


	/**
	 * Receive the client network config from the server
	 *
	 * @param connectionInfo The connection info containing the server's public key for verification.
	 * @param connection The active socket connection to the server.
	 * @return boolean for if the config was successfully received
	 */
	public static boolean receiveNetworkConfig(@NotNull ServerConnection connectionInfo, @NotNull Socket connection) {
		// Receive the network config from the server
		NetworkConfigMessage configMessage = NetworkConfigReceiver.expectNetworkConfig(connectionInfo, connection);

		// If the network config does not exist
		if (configMessage == null) {
			logger.error("Network config message does not exist");
			return false;
		}

		// Log that the config message has been received
		logger.info("Received network config from server");

		// Get the receiver uuid
		UUID uuid = UuidUtils.generateFrom(configMessage.getRawReceiverUuid());

		// if the receiver uuid does not exist
		if (uuid == null) {
			logger.error("Received network UUID does not exist");
			return false;
		}

		// Log the uuid the client has been assigned
		logger.info("Server has assigned a UUID for the client: {}", uuid);

		// Store the received uuid as the network uuid
		networkUuid = uuid;

		// Get the network config string from the config message
		String networkConfig = configMessage.getRawConfig();

		// If the config message does not contain the network config
		if (networkConfig == null) {
			logger.error("Network config message does not contains the network config");
			return false;
		}

		// Parse the config message into a list of client network configs
		List<ClientNetworkConfig> configs = NetworkConfigParser.parseNetworkConfig(networkConfig);

		// If the list of configs could not be parsed
		if (configs == null) {
			logger.error("Network config could not be parsed into client network configs");
			return false;
		}

		// Load the network config into the config manager
		networkConfigs = configs;

		// Return the successful receiving of the network config
		return true;
	}


	/**
	 * Get the UUID of the client
	 */
	public static @Nullable UUID getNetworkUuid() {
		return networkUuid;
	}


	/**
	 * Get the list of network configs
	 */
	public static @Nullable List<ClientNetworkConfig> getNetworkConfigs() {
		return networkConfigs;
	}


	/**
	 * Get the server host from the server config
	 *
	 * @return the host the server is listening on
	 */
	public static @Nullable String getServerHost() {
		// If the server config does not exist
		if (serverConfig == null) {
			logger.error("Cannot get server host: server config is null");
			return null;
		}

		// Return the host from the connection entry in the server config
		return serverConfig.host();
	}


	/**
	 * Get the server port from the server config
	 *
	 * @return the port the server is listening on
	 */
	public static @Nullable Integer getServerPort() {
		// If the server config does not exist
		if (serverConfig == null) {
			logger.error("Cannot get server port: server config is null");
			return null;
		}

		// Return the port from the connection entry in the server config
		return serverConfig.port();
	}
}
