package net.ethandankiw.core.parser.config;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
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
import net.ethandankiw.data.records.ConnectionInfo;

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
	 * @return list of parsed network configuration options in the format of [host, port]
	 */
	public static @Nullable List<ConnectionInfo> parseNetworkConfig() {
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

		// If there is not at least 2 lines (Host + Port) for at least 2 nodes
		if (lines.size() < 2) {
			logger.error("Network does not have enough nodes present in the config: {}", lines.size());
			return null;
		}

		// Parse the lines into a map
		List<Map.Entry<String, String>> config = MapUtils.splitLines(lines, ":");

		// If there are not enough parsed values to create a network
		if (config.size() < 2) {
			logger.error("Parsed config does not have enough values to create network: {}", config.size());
			return null;
		}

		// Create the per-node network config
		List<ConnectionInfo> networkConfig = new ArrayList<>();

		// For each of the nodes in the config
		config.forEach((entry) -> {
			// Get the host and port from the config
			String host = entry.getKey();
			String rawPort = entry.getValue();

			// If the host is invalid
			if (host.isBlank()) {
				logger.error("Host cannot be an empty string");
				return;
			}

			// If the port is invalid
			if (rawPort.isBlank()) {
				logger.error("Port cannot be an empty string");
				return;
			}

			// Parse the port into an integer
			Integer port = IntegerUtils.fromString(rawPort);

			// If the port is invalid
			if (port == null) {
				logger.error("Port in network config is invalid: {}", rawPort);
				return;
			}

			// Store the host and port on the map
			networkConfig.add(new ConnectionInfo(host, port));
		});

		// Return the parsed network config
		return networkConfig;

	}


	/**
	 * Parse the server configuration file from disk.
	 *
	 * @return map of parsed server configuration options in the format of (name, [host, port])
	 */
	public static @Nullable ConnectionInfo parseServerConfig() {
		// If the file reader has not been initialised
		if (reader == null) {
			logger.error("Cannot parse server config file as file reader has not been initialised");
			logger.debug("Call 'ConfigUtils.init()' before parsing server config to initialise the file reader");
			return null;
		}

		// Parse the lines from the server config file
		List<String> lines = readConfigLines(reader, SERVER_CONFIG_FILE);

		// If the config lines do not exist, or is invalid
		if (lines == null || lines.size() != 1) {
			logger.error("Server config does not have connection info");
			return null;
		}

		// Parse the lines into a config
		List<Map.Entry<String, String>> config = MapUtils.splitLines(lines, ":");

		// If there are an invalid number of parsed config values
		if (config.size() != 1) {
			logger.error("Parsed config does not have enough values to create the server: {}", config.size());
			return null;
		}

		// Get the single entry from the config
		Map.Entry<String, String> entry = config.getFirst();

		// Get the host and port from the config
		String host = entry.getKey();
		Integer port = IntegerUtils.fromString(entry.getValue());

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

		// Create the server's connection info
		return new ConnectionInfo(host, port);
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
