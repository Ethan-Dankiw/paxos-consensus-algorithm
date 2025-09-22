package net.ethandankiw.member;

import java.net.Socket;
import java.util.Map;

import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.socket.ClientSocketUtils;
import net.ethandankiw.parser.config.ConfigParser;

@SuppressWarnings({ "java:S2095", "java:S2583" })
public class CouncilMember {

	public static final Logger logger = LoggerFactory.getLogger(CouncilMember.class);


	public static void main(String[] args) {
		// Initialise config utils
		boolean initialised = ConfigParser.init();

		// If config utils could not be initialised
		if (!initialised) {
			logger.error("Unable to initialise the file reader for parsing configuration files");
			return;
		}

		// Parse the server connection config
		Map<String, Map.Entry<String, Integer>> serverConfig = ConfigParser.parseServerConfig();

		// If the server config could not be parsed
		if (serverConfig == null) {
			logger.error("Connection config to the NameServer could not be parsed");
			return;
		}

		// Get the connection info from the server config
		Map.Entry<String, Integer> connectionInfo = serverConfig.get("connection");

		// Get the host and port from the server's connection info
		String host = connectionInfo.getKey();
		Integer port = connectionInfo.getValue();

		// Make a connection to the server
		Socket client = createServerConnection(host, port);

		// If there is no connection to the server
		if (client == null) {
			logger.error("Unable to make a connection to the server");
			return;
		}

		// Attempt to close the client socket
		boolean success = ClientSocketUtils.closeConnection(client);

		// If the close attempt was not successful
		if (!success) {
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

}
