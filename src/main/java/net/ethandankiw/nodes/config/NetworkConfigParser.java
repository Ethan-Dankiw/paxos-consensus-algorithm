package net.ethandankiw.nodes.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.utils.IntegerUtils;
import net.ethandankiw.core.utils.MapUtils;
import net.ethandankiw.data.records.connection.ConnectionInfo;

public class NetworkConfigParser extends ConfigParser {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(NetworkConfigParser.class);

	// File where the network config is located at, relative to the config directory
	private static final String CONFIG_FILE = "network.config";


	/**
	 * Public Constructor
	 */
	public NetworkConfigParser() {
		// Create and store a config parser instance
		super();
	}


	/**
	 * Parse the network's connection info from disk
	 *
	 * @return list of connection info for the network [host + port]
	 */
	public @Nullable List<ConnectionInfo> parseNetworkInfo() {
		// Read the lines from the network config file
		List<String> lines = this.getLines(CONFIG_FILE);

		// If the config lines do not exist, or is invalid
		if (lines == null || lines.size() < 2) {
			logger.error("Network config does not have required connection info");
			return null;
		}

		// Parse the lines into a map
		List<Map.Entry<String, String>> connectionList = MapUtils.splitLines(lines, ":");

		// If there are not enough parsed values to create a network
		if (connectionList.size() < 2) {
			logger.error("Parsed config does not have enough values to create network: {}", connectionList.size());
			return null;
		}

		// Create the per-node network config
		List<ConnectionInfo> connectionInfo = new ArrayList<>();

		// For each of the connections listed in the config file
		connectionList.forEach((entry) -> {
			// Get the host and port from the config
			String host = entry.getKey();
			String rawPort = entry.getValue();

			// If the host or port does not exist
			if (host == null || rawPort == null) {
				logger.error("Missing the network's HOST or PORT in the network config");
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
			connectionInfo.add(new ConnectionInfo(host, port));
		});

		// Return the parsed network config
		return connectionInfo;
	}


}