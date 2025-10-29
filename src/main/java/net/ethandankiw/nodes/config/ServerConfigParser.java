package net.ethandankiw.nodes.config;

import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.utils.IntegerUtils;
import net.ethandankiw.core.utils.MapUtils;
import net.ethandankiw.data.records.connection.ConnectionInfo;

public class ServerConfigParser extends ConfigParser {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(ServerConfigParser.class);

	// File where the server config is located at, relative to the config directory
	private static final String CONFIG_FILE = "server.config";


	/**
	 * Public Constructor
	 */
	public ServerConfigParser() throws IllegalStateException {
		// Create and store a config parser instance
		super();
	}


	/**
	 * Parse the server connection info from disk
	 *
	 * @return the connection information for the server (host + port)
	 */
	public @Nullable ConnectionInfo parseConnectionInfo() {
		// Read the lines from the server config file
		List<String> lines = this.getLines(CONFIG_FILE);

		// If the config lines do not exist, or is invalid
		if (lines == null || lines.size() != 1) {
			logger.error("Server config does not have required connection info");
			return null;
		}

		// Parse the lines into a config
		List<Map.Entry<String, String>> config = MapUtils.splitLines(lines, ":");

		// If there are an invalid number of parsed config values
		if (config.size() != 1) {
			logger.error("Server Config file should contain only 1 line but got {} lines", config.size());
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
}