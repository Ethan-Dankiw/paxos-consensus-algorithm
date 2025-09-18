package net.ethandankiw.server;

import java.net.ServerSocket;
import java.net.SocketException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.file.FileReader;
import net.ethandankiw.parser.file.FileParser;
import net.ethandankiw.socket.ServerSocketUtils;
import net.ethandankiw.utils.IntegerUtils;
import net.ethandankiw.utils.MapUtils;

public class NameServer {

	private static final Logger logger = LoggerFactory.getLogger(NameServer.class);

	// Directory where the server config is stored
	private static final String CONFIG_DIRECTORY = "src/main/resources";

	// File where the server config is located at, relative to the config directory
	private static final String CONFIG_FILE = "server.config";


	public static void main(String[] args) throws SocketException {
		// Create a new file reader
		FileReader reader = new FileReader();

		// Initialise the read with the resources directory
		reader.setDirectory(CONFIG_DIRECTORY);

		// Read from the server config to get the host and port number to start the server socket on
		Path configPath = reader.getFile(CONFIG_FILE);

		// If there is no config path
		if (configPath == null) {
			logger.error("Unable to find server config file at path");
			return;
		}

		// Parse the config file into lines
		List<String> configLines = FileParser.parseFileLines(configPath);

		// Verify that there is two values (Host + Port Number)
		if (configLines.size() < 2) {
			logger.error("Server config file has invalid number of values: expected 2");
			return;
		}

		// Parse the config into a map
		Map<String, String> config = parseConfigLines(configLines);

		// DEBUG: Find and print the hostname
		String host = config.get("host");
		logger.info("Found Host: '{}'", host);

		// DEBUG: Find and print the port
		Integer port = IntegerUtils.fromString(config.get("port"));
		// If the port is invalid
		if (port == null) {
			logger.error("Parsing port from config resulted in null value");
			return;
		}

		logger.info("Found Port: '{}'", port);

		// Create a server socket
		Optional<ServerSocket> optSocket = ServerSocketUtils.createSocket(port);

		// If the server socket doesn't exist
		if (optSocket.isEmpty()) {
			String msg = "Unable to create server socket";
			logger.error(msg);
			throw new SocketException(msg);
		}

		// Get the server socket
		ServerSocket socket = optSocket.get();

		// Check that the socket is listening on the correct port
		int listeningOn = socket.getLocalPort();
		if (listeningOn != port) {
			String msg = String.format("Server socket listening on port %d " + "instead of %d", listeningOn, port);
			logger.error(msg);
			throw new SocketException(msg);
		}

		// Attempt to close the server socket
		boolean success = ServerSocketUtils.closeConnection(socket);

		// If the close attempt was not successful
		if (!success) {
			String msg = "Unable to close server socket";
			logger.error(msg);
			throw new SocketException(msg);
		}
	}



	public static Map<String, String> parseConfigLines(List<String> lines) {
		// Define the config key value map
		Map<String, String> config = new HashMap<>();

		// Loop over the lines in the config
		lines.forEach(line -> {
			// Attempt to split the config line based on equals sign
			Map.Entry<String, String> keyValue = MapUtils.splitKeyValue(line, "=");

			// If invalid split
			if (keyValue == null) {
				logger.warn("Unable to split config line: {}", line);
				return;
			}

			// Put the key value pair into the config map
			config.put(keyValue.getKey(), keyValue.getValue());
		});

		// Return the mapped config
		return config;
	}
}