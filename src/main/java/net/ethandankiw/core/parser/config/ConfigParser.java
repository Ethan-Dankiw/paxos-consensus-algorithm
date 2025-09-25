package net.ethandankiw.core.parser.config;

import java.io.File;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.TestOnly;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.file.FileReader;
import net.ethandankiw.core.parser.file.FileParser;
import net.ethandankiw.core.utils.IntegerUtils;
import net.ethandankiw.core.utils.MapUtils;

public class ConfigParser {

	public static final Logger logger = LoggerFactory.getLogger(ConfigParser.class);

	// Directory where the server config is stored
	private static final String DEFAULT_CONFIG_DIRECTORY = "src/main/resources";

	// File where the server config is located at, relative to the config directory
	private static final String SERVER_CONFIG_FILE = "server.config";

	// File where the network config is located at, relative to the config directory
	private static final String NETWORK_CONFIG_FILE = "network.config";

	// Active config directory and reader
	private static @Nullable FileReader reader;
	private static @Nullable FileParser parser;
	private static @Nullable String configDirectory;


	private ConfigParser() {
	}


	/**
	 * Initialise the config utils by creating a file reader for the default config directory.
	 */
	public static boolean init() {
		return init(DEFAULT_CONFIG_DIRECTORY);
	}


	/**
	 * Initialise the config utils by creating a file reader for a custom config directory.
	 *
	 * @param directory Directory where configuration files are stored.
	 * @return true if initialised successfully, false otherwise.
	 */
	public static boolean init(@Nullable String directory) {
		if (directory == null || directory.isBlank()) {
			logger.error("Cannot initialise config parser: directory is null or blank");
			return false;
		}

		FileReader fileReader = new FileReader();
		boolean initialised = fileReader.setDirectory(directory);

		if (!initialised) {
			logger.error("Could not initialise file reader for the config directory: {}", directory);
			return false;
		}

		reader = fileReader;
		configDirectory = directory;

		return true;
	}


	/**
	 * Parse the network configuration file from disk.
	 *
	 * @return map of parsed network configuration options in the format of (name, [host, port])
	 */
	public static @Nullable Map<String, Map.Entry<String, Integer>> parseNetworkConfig() {
		// If the file reader has not been initialised
		if (reader == null) {
			logger.error("Cannot parse network config file as file reader has not been initialised");
			logger.debug("Call 'ConfigUtils.init()' before parsing network config to initialise the file reader");
			return null;
		}

		// Parse the lines from the network config file
		List<String> lines = readConfigLines(reader, NETWORK_CONFIG_FILE);

		// If the config lines do not exist
		if (lines == null) {
			logger.error("Network config does not have enough values to create network");
			return null;
		}

		// If there is not at least 4 lines (2x Host + Port)
		if (lines.size() < 4) {
			logger.error("Network does not have enough nodes present in the config: {}", lines.size());
			return null;
		}

		// Parse the lines into a map
		Map<String, String> config = MapUtils.splitLines(lines, "=");

		// If there are not enough parsed values to create a network
		if (config.size() < 4) {
			logger.error("Parsed config does not have enough values to create network: {}", config.size());
			return null;
		}

		// If there is not an even number of values in the map
		if (config.size() % 2 != 0) {
			logger.error("Network has malformed number of values, each node needs a host + port: {}", config.size());
			return null;
		}

		// Create the per-node network config
		Map<String, Map.Entry<String, Integer>> networkConfig = new HashMap<>();

		// Calculate the expected number of nodes in the server
		int nodes = config.size() / 2;

		// Loop over every node in the network
		for (int node = 1; node <= nodes; node++) {
			// Create the node key for the network config
			String nodeKey = String.format("node%d", node);

			// Create the strings to access the host and port from the config
			String hostKey = String.format("%s_host", nodeKey);
			String portKey = String.format("%s_port", nodeKey);

			// Get the host and port from the map
			String host = config.get(hostKey);
			Integer port = IntegerUtils.fromString(config.get(portKey));

			// If the host does not exist
			if (host == null) {
				logger.error("Node {} HOST does not exist on the config", node);
				return null;
			}

			// If the port does not exist
			if (port == null) {
				logger.error("Node {} PORT does not exist on the config", node);
				return null;
			}

			// Store the host and port on the map
			networkConfig.put(nodeKey, Map.entry(host, port));
		}

		// Return the parsed network config
		return networkConfig;

	}


	/**
	 * Parse the server configuration file from disk.
	 *
	 * @return map of parsed server configuration options in the format of (name, [host, port])
	 */
	public static @Nullable Map<String, Map.Entry<String, Integer>> parseServerConfig() {
		// If the file reader has not been initialised
		if (reader == null) {
			logger.error("Cannot parse server config file as file reader has not been initialised");
			logger.debug("Call 'ConfigUtils.init()' before parsing server config to initialise the file reader");
			return null;
		}

		// Parse the lines from the server config file
		List<String> lines = readConfigLines(reader, SERVER_CONFIG_FILE);

		// If the config lines do not exist
		if (lines == null) {
			logger.error("Server config does not have enough values to create network");
			return null;
		}

		// If there is not at least 2 lines (Host + Port)
		if (lines.size() != 2) {
			logger.error("Server does not have enough values to initialise: {}", lines.size());
			return null;
		}

		// Parse the lines into a config
		Map<String, String> config = MapUtils.splitLines(lines, "=");

		// If there are an invalid number of parsed config values
		if (config.size() != 2) {
			logger.error("Parsed config does not have enough values to create the server: {}", config.size());
			return null;
		}

		// Get the host and port from the config
		String host = config.get("host");
		Integer port = IntegerUtils.fromString(config.get("port"));

		// If the host does not exist
		if (host == null) {
			logger.error("Server HOST does not exist on the config");
			return null;
		}

		// If the port does not exist
		if (port == null) {
			logger.error("Server PORT does not exist on the config");
			return null;
		}

		// Create the server config
		Map<String, Map.Entry<String, Integer>> serverConfig = new HashMap<>();

		// Store the host and port on the server config
		serverConfig.put("connection", Map.entry(host, port));

		// Return the server config
		return serverConfig;
	}


	/**
	 * Read in all the lines from the specified configuration file
	 *
	 * @return List of all the lines from the config file
	 */
	private static @Nullable List<String> readConfigLines(FileReader reader, String relativePath) {
		// Get the absolute path to the config path
		Path configPath = reader.getFile(relativePath);

		// If the path is invalid or doesn't exist
		if (configPath == null) {
			String path = configDirectory + File.separator + relativePath;
			logger.error("Path to config file could not be found: {}", path);
			return null;
		}

		// Parse the config into lines
		List<String> lines = FileParser.parseFileLines(configPath);

		// If the contents of the file is empty
		if (lines.isEmpty()) {
			logger.error("Contents of config file is empty: {}", configPath);
			return null;
		}

		// Return the lines from the config file
		return lines;
	}


	/**
	 * Reset the config parser
	 */
	@TestOnly
	public static void reset() {
		// Set the reader and directory to null
		reader = null;
		configDirectory = null;
	}

}
