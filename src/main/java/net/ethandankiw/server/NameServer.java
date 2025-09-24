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

	// Define how long the server should accept client connections for
	private static final Integer DURATION = 1;
	private static final TimeUnit DURATION_UNIT = TimeUnit.MINUTES;


	public static void main(String[] args) {

		// Initialise the server
		boolean initialised = initialiseServer();

		// If the server was not initialised
		if (!initialised) {
			logger.error("NameServer could not be initialised");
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

		// Get the connection info for the server
		Map.Entry<String, Integer> connectionInfo = getServerConnectionInfo();

		// If the connection info for the server cannot be fetched
		if (connectionInfo == null) {
			logger.error("Unable to get connection info for NameServer");
			return;
		}

		// Get the host and port from the server's connection info
		String host = connectionInfo.getKey();
		Integer port = connectionInfo.getValue();

		// Create the server using the host and port
		ServerSocket server = startServer(host, port);

		// If the server socket doesn't exist
		if (server == null) {
			logger.error("Unable to start the server");
			return;
		}

		// Accept a connection from a client
		Socket client = ServerSocketUtils.acceptConnection(server);

		// If the client connection does not exist
		if (client == null) {
			logger.error("Unable to accept client connection");
			return;
		}

		// Handle the client connection
		handleClient(client);

		// Close the server socket
		closeServer(server);
	}


	private static boolean initialiseServer() {
		// Log that keys are being generated
		logger.debug("Generating RSA keys...");

		// Generate RSA keys
		boolean generated = KeyManager.generateKeys();

		// If the keys could not be generated
		if (!generated) {
			logger.error("Unable to generate RSA keys for the NameServer");
			return false;
		}

		// Initialise config utils
		boolean initialised = ConfigParser.init();

		// If config utils could not be initialised
		if (!initialised) {
			logger.error("Unable to initialise the file reader for parsing configuration files");
			return false;
		}

		// If keys can be generated, and the config parser has initialised
		return true;
	}


	private static @Nullable Map.Entry<String, Integer> getServerConnectionInfo() {
		// Parse the server connection config
		Map<String, Map.Entry<String, Integer>> serverConfig = ConfigParser.parseServerConfig();

		// If the server config could not be parsed
		if (serverConfig == null) {
			logger.error("NameServer config could not be parsed");
			return null;
		}

		// Log the parsing of the network config
		logger.debug("Server config has been parsed");

		// Get the connection info from the server config
		return serverConfig.get("connection");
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


	private static @Nullable ServerSocket startServer(@Nullable String host, @Nullable Integer port) {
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
		ServerSocket server = ServerSocketUtils.createSocket(host, port);

		// If the server socket doesn't exist
		if (server == null) {
			logger.error("Unable to create server socket");
			return null;
		}

		// Check that the socket is listening on the correct port
		int localPort = server.getLocalPort();
		if (localPort != port) {
			logger.error("Server socket listening on port {} instead of {}", localPort, port);

			// Close the server
			closeServer(server);
			return null;
		}

		// Define a three-minute timeout on the server socket before deeming the network incomplete
		boolean timeoutSuccess = ServerSocketUtils.setTimeout(server, DURATION, DURATION_UNIT);

		// If the server socket does not have a set timeout
		if (!timeoutSuccess) {
			logger.error("Server socket does not have a timeout and will wait indefinitely for clients to connect");
			logger.error("Closing the server socket as it should only allow clients to connect within a small window");

			// Close the server socket
			closeServer(server);
			return null;
		}

		// Format the unit to be contextual to the duration
		String stringUnit = DURATION_UNIT.toString();
		String formattedUnit = (DURATION != 1 ? stringUnit : stringUnit.substring(0, stringUnit.length() - 1));

		// Log that the server socket has a timeout
		logger.info("Server socket will accept connections within the next {} {}", DURATION, formattedUnit);

		// Log that the server is now listening for connections
		logger.info("Server is now listening for connections from client nodes on port {}...", localPort);

		// Return the created server
		return server;
	}


	private static void handleClient(@NotNull Socket client) {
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

		// If the message does not exist
		if (clientMessage == null) {
			logger.error("Unable to parse client message");
			return;
		}

		// Get the public key
		String keyString = clientMessage.getPublicKey();

		// Get the payload signature
		String signature = clientMessage.getSignature();

		// Stringify the payload
		String payload = clientMessage.stringifyPayload();

		// If the payload cannot be converted to a string
		if (payload == null) {
			logger.error("Unable to verify client message as payload does not exist");
			return;
		}

		// Verify the payload
		boolean valid = KeyManager.verify(payload, signature, keyString);

		// If the payload is invalid
		if (!valid) {
			logger.error("Unable to verify client message");
			return;
		}

		// Close the server-side client socket
		closeServersideClient(client);
	}
}