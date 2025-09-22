package net.ethandankiw.server;

import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.message.PublicKeyMessage;
import net.ethandankiw.managers.KeyManager;
import net.ethandankiw.parser.config.ConfigParser;
import net.ethandankiw.socket.ClientSocketUtils;
import net.ethandankiw.socket.InputStreamUtils;
import net.ethandankiw.socket.ServerSocketUtils;

@SuppressWarnings({ "java:S2095", "java:S2583" })
public class NameServer {

	private static final Logger logger = LoggerFactory.getLogger(NameServer.class);


	public static void main(String[] args) {

		// Log that keys are being generated
		logger.debug("Generating RSA keys...");

		// Generate RSA keys
		boolean generated = KeyManager.generateKeys();

		// If the keys could not be generated
		if (!generated) {
			logger.error("Unable to generate RSA keys for the NameServer");
			return;
		}

		// Initialise config utils
		boolean initialised = ConfigParser.init();

		// If config utils could not be initialised
		if (!initialised) {
			logger.error("Unable to initialise the file reader for parsing configuration files");
			return;
		}

		// Parse the network connection information
		Map<String, Map.Entry<String, Integer>> networkConfig = ConfigParser.parseNetworkConfig();

		// If the network config could not be parsed
		if (networkConfig == null) {
			logger.error("Network config could not be parsed");
			return;
		}

		// Log the parsing of the network config
		logger.debug("Network config has been parsed");

		// Calculate the number of expected nodes that should make a connection to the server
		int expectedConnections = networkConfig.size();

		// If there are not enough nodes in the network
		if (expectedConnections < 2) {
			logger.error("Not enough nodes present in the network to form a communication channel");
			return;
		}

		// Print the number of nodes that should make a connection to the server before starting PAXOS algorithm
		logger.info("Expecting {} nodes to connect", expectedConnections);

		// Parse the server connection config
		Map<String, Map.Entry<String, Integer>> serverConfig = ConfigParser.parseServerConfig();

		// If the server config could not be parsed
		if (serverConfig == null) {
			logger.error("NameServer config could not be parsed");
			return;
		}

		// Log the parsing of the network config
		logger.debug("Server config has been parsed");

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
		int localPort = server.getLocalPort();
		if (localPort != port) {
			logger.error("Server socket listening on port {} instead of {}", localPort, port);
			return;
		}

		// Define how long the server socket should set its timeout to
		Integer duration = 1;
		TimeUnit unit = TimeUnit.MINUTES;

		// Define a three-minute timeout on the server socket before deeming the network incomplete
		boolean timeoutSuccess = ServerSocketUtils.setTimeout(server, duration, unit);

		// If the server socket does not have a set timeout
		if (!timeoutSuccess) {
			logger.error("Server socket does not have a timeout and will wait indefinitely for clients to connect");
			logger.error("Closing the server socket as it should only allow clients to connect within a small window");

			// Close the server socket
			closeServer(server);
			return;
		}

		// Format the unit to be contextual to the duration
		String stringUnit = unit.toString();
		@SuppressWarnings("ConstantValue")
		String formattedUnit = (duration != 1 ? stringUnit : stringUnit.substring(0, stringUnit.length() - 1));

		// Log that the server socket has a timeout
		logger.info("Server socket will accept connections within the next {} {}", duration, formattedUnit);

		// Log that the server is now listening for connections
		logger.info("Server is now listening for connections from client nodes on port {}...", localPort);

		// Accept a connection from a client
		Socket client = ServerSocketUtils.acceptConnection(server);

		// If the client connection does not exist
		if (client == null) {
			logger.error("Unable to accept client connection");
			return;
		}

		// Get the input steam for the client socket (client -> server communication)
		InputStream stream = InputStreamUtils.getInputStream(client);

		// If the input stream does not exist
		if (stream == null) {
			logger.error("Unable to retrieve public key from the client as the input stream does not exist");
			return;
		}

		// Read from the input stream
		String input = InputStreamUtils.readInputStream(stream);

		// If there is no input data from the client
		if (input == null) {
			logger.error("No data was sent from the client");
			return;
		}

		// Create a PublicKeyMessage object from the input data
		PublicKeyMessage clientMessage = PublicKeyMessage.from(input);

		// Close the server-side client socket
		closeServersideClient(client);

		// Close the server socket
		closeServer(server);
	}

	private static void closeServersideClient(@NotNull Socket client) {
		// Attempt to close the client socket
		boolean closed = ClientSocketUtils.closeConnection(client);

		// If the close attempt was not successful
		if (!closed) {
			logger.error("Unable to close server-side client connection");
		}
	}

	private static void closeServer(@NotNull ServerSocket server) {
		// Attempt to close the server socket
		boolean closed = ServerSocketUtils.closeConnection(server);

		// If the close attempt was not successful
		if (!closed) {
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