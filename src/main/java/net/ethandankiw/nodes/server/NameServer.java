package net.ethandankiw.nodes.server;

import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.messaging.MessageFactory;
import net.ethandankiw.core.messaging.MessageVerifier;
import net.ethandankiw.core.socket.ClientSocketUtils;
import net.ethandankiw.core.socket.InputStreamUtils;
import net.ethandankiw.core.socket.ServerSocketUtils;
import net.ethandankiw.data.messages.PublicKeyMessage;

@SuppressWarnings({ "java:S2095", "java:S2583" })
public class NameServer {

	private static final Logger logger = LoggerFactory.getLogger(NameServer.class);


	public static void main(String[] args) {

		// Initialise the server
		boolean initialised = ServerInitialiser.init();

		// If the server was not initialised
		if (!initialised) {
			logger.error("NameServer could not be initialised");
			return;
		}

		// Create the server using the host and port
		ServerSocket server = ServerSocketManager.startServer();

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
		ServerSocketManager.closeServer(server);
	}


	private static void closeServersideClient(@NotNull Socket client) {
		// Attempt to close the client socket
		boolean closed = ClientSocketUtils.closeConnection(client);

		// If the close attempt was not successful
		if (!closed) {
			logger.error("Unable to close server-side client connection");
		}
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
		PublicKeyMessage message = (PublicKeyMessage) MessageFactory.fromJson(input);

		// If the message does not exist
		if (message == null) {
			logger.error("Unable to parse client message");
			return;
		}

		// Verify that the message is valid
		boolean valid = MessageVerifier.verify(message);

		// If the payload is invalid
		if (!valid) {
			logger.error("Unable to verify client message");
			return;
		}

		// Close the server-side client socket
		closeServersideClient(client);
	}
}