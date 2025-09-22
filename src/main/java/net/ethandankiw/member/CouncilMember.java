package net.ethandankiw.member;

import java.io.OutputStream;
import java.net.Socket;
import java.security.PublicKey;
import java.util.Map;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.PublicKeyMessage;
import net.ethandankiw.managers.KeyManager;
import net.ethandankiw.socket.ClientSocketUtils;
import net.ethandankiw.parser.config.ConfigParser;
import net.ethandankiw.socket.OutputStreamUtils;
import net.ethandankiw.utils.UuidUtils;

@SuppressWarnings({ "java:S2095", "java:S2583" })
public class CouncilMember {

	public static final Logger logger = LoggerFactory.getLogger(CouncilMember.class);

	// Store the display name of the council member
	// TODO: Change the name dependent on the argument specified in the Assignment 03 - PAXOS specification
	private static final String displayName = "CouncilMember";

	// Generate a unique identifier for the council member
	private static final UUID uuid = UuidUtils.generate();


	public static void main(String[] args) {
		// Log that keys are being generated
		logger.debug("Generating RSA keys...");

		// Generate RSA keys
		boolean generated = KeyManager.generateKeys();

		// If the keys could not be generated
		if (!generated) {
			logger.error("Unable to generate RSA keys for the CouncilMember");
			return;
		}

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

		// Create a new message object for the public key
		PublicKeyMessage message = new PublicKeyMessage(uuid);

		// Get the base64 encoded public key
		String publicKey = KeyManager.getEncodedPublicKey();

		// If the public key does not exist
		if (publicKey == null) {
			logger.error("Base64 encoded public key does not exist");
			logger.debug("Unable to send message, closing client socket");

			// Close the connection to the server
			closeServerConnection(client);
			return;
		}

		// Store required information in the message payload
		message.storePayload(displayName, publicKey);

		// Stringify the message so it can be sent over the socket connection
		String messageString = message.stringifyMessage();

		// Verify that the message could be stringified
		if (messageString == null) {
			logger.error("Unable to generate public key message");
			return;
		}

		// Log that message has been generated
		logger.debug("Public key message has been generated, now sending to server...");

		// Get the output steam for the client socket (client -> server communication)
		OutputStream stream = OutputStreamUtils.getOutputStream(client);

		// If the output stream does not exist
		if (stream == null) {
			logger.error("Unable to send public key to server as client output stream does not exist");
			return;
		}

		// Write the public key message to the output stream (send it to the server)
		// TODO: Format the message using HTTP
		int written = OutputStreamUtils.writeOutputStream(stream, messageString);

		// Get the number of bytes in the message string
		int messageLength = messageString.getBytes().length;

		// If the number of bytes written to the server does not match the message length
		if (written != messageLength) {
			logger.error("Number of bytes written to the server {} does not match the message length of {}", written, messageLength);
			logger.error("Closing client socket due to unforeseeable side effects that may occur");

			// Close the connection to the server
			closeServerConnection(client);
			return;
		}

		// Log that the public key was sent to the server
		logger.debug("Public key message has been sent to the server");

		// Close the connection to the server
		closeServerConnection(client);
	}



	private static void closeServerConnection(@NotNull Socket client) {
		// Attempt to close the client socket
		boolean closed = ClientSocketUtils.closeConnection(client);

		// If the close attempt was not successful
		if (!closed) {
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
