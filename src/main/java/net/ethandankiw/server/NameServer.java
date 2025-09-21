package net.ethandankiw.server;

import java.net.ServerSocket;
import java.net.SocketException;
import java.util.Map;

import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.socket.ServerSocketUtils;
import net.ethandankiw.utils.ConfigUtils;

@SuppressWarnings({ "java:S2095", "java:S2583" })
public class NameServer {

	private static final Logger logger = LoggerFactory.getLogger(NameServer.class);


	public static void main(String[] args) throws SocketException {

		// Initialise config utils
		boolean initialised = ConfigUtils.init();

		// If config utils could not be initialised
		if (!initialised) {
			logger.error("Unable to initialise the file reader for parsing configuration files");
			return;
		}

		// Parse the network connection information
		Map<String, Map.Entry<String, Integer>> networkConfig = ConfigUtils.parseNetworkConfig();

		// Calculate the number of expected nodes that should make a connection to the server
		int expectedConnections = networkConfig.size();

		// Print the number of nodes that should make a connection to the server before starting PAXOS algorithm
		logger.info("Expecting {} nodes to connect", expectedConnections);

		// Parse the server connection config
		Map<String, Map.Entry<String, Integer>> serverConfig = ConfigUtils.parseServerConfig();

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
}