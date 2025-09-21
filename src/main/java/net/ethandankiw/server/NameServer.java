package net.ethandankiw.server;

import java.io.File;
import java.net.ServerSocket;
import java.net.SocketException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.file.FileReader;
import net.ethandankiw.parser.file.FileParser;
import net.ethandankiw.socket.ServerSocketUtils;
import net.ethandankiw.utils.IntegerUtils;
import net.ethandankiw.utils.MapUtils;

@SuppressWarnings({ "java:S2095", "java:S2583" })
public class NameServer {

	private static final Logger logger = LoggerFactory.getLogger(NameServer.class);

	// Directory where the server config is stored
	private static final String CONFIG_DIRECTORY = "src/main/resources";

	// File where the server config is located at, relative to the config directory
	private static final String SERVER_CONFIG_FILE = "server.config";

	// File where the network config is located at, relative to the config directory
	private static final String NETWORK_CONFIG_FILE = "network.config";


	public static void main(String[] args) throws SocketException {
		// Create a new file reader
		FileReader reader = new FileReader();

		// Initialise the read with the resources directory
		reader.setDirectory(CONFIG_DIRECTORY);

		// Parse the network connection information
		Map<String, Map.Entry<String, Integer>> networkConfig = parseNetworkConfig(reader);

		// Calculate the number of expected nodes that should make a connection to the server
		int expectedConnections = networkConfig.size();

		// Print the number of nodes that should make a connection to the server before starting PAXOS algorithm
		logger.info("Expecting {} nodes to connect", expectedConnections);

		// Parse the server connection config
		Map<String, Map.Entry<String, Integer>> serverConfig = parseServerConfig(reader);

		// Get the connection info from the server config
		Map.Entry<String, Integer> connectionInfo = serverConfig.get("connection");

		// Get the host and port from the server's connection info
		String host = connectionInfo.getKey();
		Integer port = connectionInfo.getValue();

		// Create the server using the host and port
		ServerSocket server = createServer(host, port);

		// If the server socket doesn't exist
		if (server == null) {
			String msg = "Unable to create server socket";
			logger.error(msg);
			throw new SocketException(msg);
		}

		// Check that the socket is listening on the correct port
		int listeningOn = server.getLocalPort();
		if (listeningOn != port) {
			String msg = String.format("Server socket listening on port %d " + "instead of %d", listeningOn, port);
			logger.error(msg);
			throw new SocketException(msg);
		} else {
			logger.info("Server is now listening for connections from client nodes...");
		}

		// Attempt to close the server socket
		boolean success = ServerSocketUtils.closeConnection(server);

		// If the close attempt was not successful
		if (!success) {
			String msg = "Unable to close server socket";
			logger.error(msg);
			throw new SocketException(msg);
		}
	}

	private static ServerSocket createServer(@Nullable String host, @Nullable Integer port) {
		// If the host is invalid
		if (host == null) {
			String msg = "Cannot create server as there is no associated host";
			logger.error(msg);
			throw new NullPointerException(msg);
		}

		// If the port is invalid
		if (port == null) {
			String msg = "Cannot create server as there is no associated port";
			logger.error(msg);
			throw new NullPointerException(msg);
		}

		// Create and return a server socket
		return ServerSocketUtils.createSocket(host, port);
	}


	private static Map<String, Map.Entry<String, Integer>> parseNetworkConfig(FileReader reader) {
		// Parse the lines from the network config file
		List<String> lines = readConfigLines(reader, NETWORK_CONFIG_FILE);

		// If there is not at least 4 lines (2x Host + Port)
		if (lines.size() < 4) {
			String msg = "Network does not have enough nodes present in the config: " + lines.size();
			logger.error(msg);
			throw new IllegalArgumentException(msg);
		}

		// Parse the lines into a map
		Map<String, String> config = MapUtils.splitLines(lines, "=");

		// If there are not enough parsed values to create a network
		if (config.size() < 4) {
			String msg = "Parsed config does not have enough values to create network: " + config.size();
			logger.error(msg);
			throw new IllegalArgumentException(msg);
		}

		// If there is not an even number of values in the map
		if (config.size() % 2 != 0) {
			String msg = "Network has malformed number of values, each node needs a host + port: " + config.size();
			logger.error(msg);
			throw new IllegalArgumentException(msg);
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
				String msg = String.format("Node %d HOST does not exist on the config", node);
				logger.error(msg);
				throw new NullPointerException(msg);
			}

			// If the port does not exist
			if (port == null) {
				String msg = String.format("Node %d PORT does not exist on the config", node);
				logger.error(msg);
				throw new NullPointerException(msg);
			}

			// Store the host and port on the map
			networkConfig.put(nodeKey, Map.entry(host, port));
		}

		// Return the parsed network config
		return networkConfig;

	}


	private static Map<String, Map.Entry<String, Integer>> parseServerConfig(FileReader reader) {
		// Parse the lines from the server config file
		List<String> lines = readConfigLines(reader, SERVER_CONFIG_FILE);

		// If there is not at least 2 lines (Host + Port)
		if (lines.size() != 2) {
			String msg = "Server does not have enough values to initialise: " + lines.size();
			logger.error(msg);
			throw new IllegalArgumentException(msg);
		}

		// Parse the lines into a config
		Map<String, String> config = MapUtils.splitLines(lines, "=");

		// If there are an invalid number of parsed config values
		if (config.size() != 2) {
			String msg = "Parsed config does not have enough values to create the server: " + config.size();
			logger.error(msg);
			throw new IllegalArgumentException(msg);
		}

		// Get the host and port from the config
		String host = config.get("host");
		Integer port = IntegerUtils.fromString(config.get("port"));

		// If the host does not exist
		if (host == null) {
			String msg = "Server HOST does not exist on the config";
			logger.error(msg);
			throw new NullPointerException(msg);
		}

		// If the port does not exist
		if (port == null) {
			String msg = "Server PORT does not exist on the config";
			logger.error(msg);
			throw new NullPointerException(msg);
		}

		// Create the server config
		Map<String, Map.Entry<String, Integer>> serverConfig = new HashMap<>();

		// Store the host and port on the server config
		serverConfig.put("connection", Map.entry(host, port));

		// Return the server config
		return serverConfig;
	}


	private static List<String> readConfigLines(FileReader reader, String relativePath) {
		// Get the absolute path to the config pile
		Path configPath = reader.getFile(relativePath);

		// If the path is invalid or doesn't exist
		if (configPath == null) {
			String path = CONFIG_DIRECTORY + File.separator + relativePath;
			String msg = "Path to config file could not be found: " + path;
			logger.error(msg);
			throw new IllegalArgumentException(msg);
		}

		// Parse the config into lines
		List<String> lines = FileParser.parseFileLines(configPath);

		// If the contents of the file is empty
		if (lines.isEmpty()) {
			String msg = "Contents of config file is empty: " + configPath;
			logger.error(msg);
			throw new NullPointerException(msg);
		}

		// Return the lines from the config file
		return lines;
	}
}