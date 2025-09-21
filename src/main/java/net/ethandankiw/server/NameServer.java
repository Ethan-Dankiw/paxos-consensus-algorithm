package net.ethandankiw.server;

import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.Map;

import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.socket.ClientSocketUtils;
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

		// If the network config could not be parsed
		if (networkConfig == null) {
			logger.error("Network config could not be parsed");
			return;
		}

		// Calculate the number of expected nodes that should make a connection to the server
		int expectedConnections = networkConfig.size();

		// Print the number of nodes that should make a connection to the server before starting PAXOS algorithm
		logger.info("Expecting {} nodes to connect", expectedConnections);

		// Parse the server connection config
		Map<String, Map.Entry<String, Integer>> serverConfig = ConfigUtils.parseServerConfig();

		// If the server config could not be parsed
		if (serverConfig == null) {
			logger.error("NameServer config could not be parsed");
			return;
		}

		// Get the connection info from the server config
		Map.Entry<String, Integer> connectionInfo = serverConfig.get("connection");

		// Get the host and port from the server's connection info
		String host = connectionInfo.getKey();
		Integer port = connectionInfo.getValue();

		// Create the server using the host and port
		ServerSocket server = createServer(host, port);

		// If the server socket doesn't exist
		if (server == null) {
			logger.error("Unable to create server socket");
			return;
		}

		// Check that the socket is listening on the correct port
		int listeningOn = server.getLocalPort();
		if (listeningOn != port) {
			logger.error("Server socket listening on port {} instead of {}", listeningOn, port);
			return;
		} else {
			logger.info("Server is now listening for connections from client nodes...");
		}

		// Accept a connection from a client
		Socket client = ServerSocketUtils.acceptConnection(server);

		// If the client connection does not exist
		if (client == null) {
			logger.error("Unable to accept client connection");
			return;
		}

		// Attempt to close the client socket
		boolean clientClosed = ClientSocketUtils.closeConnection(client);

		// If the client socket could not be closed
		if (!clientClosed) {
			logger.error("Unable to close client connection");
			return;
		}

		// Attempt to close the server socket
		boolean serverClosed = ServerSocketUtils.closeConnection(server);

		// If the close attempt was not successful
		if (!serverClosed) {
			logger.error("Unable to close server socket");
		}
	}


	private static @Nullable ServerSocket createServer(@Nullable String host, @Nullable Integer port) {
		// If the host is invalid
		if (host == null) {
			logger.error("Cannot create server as there is no associated host");
			return null;
		}

		// If the port is invalid
		if (port == null) {
			logger.error("Cannot create server as there is no associated port");
			return null;
		}

		// Create and return a server socket
		return ServerSocketUtils.createSocket(host, port);
	}
}