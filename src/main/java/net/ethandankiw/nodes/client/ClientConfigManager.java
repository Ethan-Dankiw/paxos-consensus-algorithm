package net.ethandankiw.nodes.client;

import java.util.List;

import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.parser.config.ConfigParser;
import net.ethandankiw.data.records.ClientNetworkConfig;
import net.ethandankiw.data.records.ConnectionInfo;

public class ClientConfigManager {

	public static final Logger logger = LoggerFactory.getLogger(ClientConfigManager.class);

	private static @Nullable ConnectionInfo serverConfig;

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
	 * Load the list of network configs
	 */
	public static void loadNetworkConfigs(List<ClientNetworkConfig> configs) {
		networkConfigs = configs;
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
