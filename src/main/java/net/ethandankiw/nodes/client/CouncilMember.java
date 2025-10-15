package net.ethandankiw.nodes.client;

import java.io.InputStream;
import java.net.Socket;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.crypto.KeyManager;
import net.ethandankiw.core.messaging.MessageFactory;
import net.ethandankiw.core.messaging.MessageHandler;
import net.ethandankiw.core.messaging.MessageSecurity;
import net.ethandankiw.core.messaging.MessageVerifier;
import net.ethandankiw.core.parser.json.JsonParser;
import net.ethandankiw.core.socket.ClientSocketUtils;
import net.ethandankiw.core.socket.InputStreamUtils;
import net.ethandankiw.core.utils.UuidUtils;
import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.messages.NetworkConfigMessage;
import net.ethandankiw.data.messages.PublicKeyMessage;
import net.ethandankiw.data.records.ServerConnection;
import net.ethandankiw.nodes.key.ClientKeyExchange;

@SuppressWarnings({ "java:S2095", "java:S2583" })
public class CouncilMember {

	public static final Logger logger = LoggerFactory.getLogger(CouncilMember.class);

	// Store the display name of the council member
	// TODO: Change the name dependent on the argument specified in the Assignment 03 - PAXOS specification
	private static final String DISPLAY_NAME = "CouncilMember";

	// Generate a unique identifier for the council member
	private static final UUID uuid = UuidUtils.generate();

	// Connection information for the server
	private static @Nullable ServerConnection serverConnection;


	public static void main(String[] args) {
		// Initialise the client
		boolean initialised = ClientInitialiser.init();

		// If the client could not be initialised
		if (!initialised) {
			logger.error("Client could not be initialised");
			return;
		}

		// Get the host and port from the server's connection info
		String host = ClientConfigManager.getServerHost();
		Integer port = ClientConfigManager.getServerPort();

		// Make a connection to the server
		Socket client = createServerConnection(host, port);

		// If there is no connection to the server
		if (client == null) {
			logger.error("Unable to make a connection to the server");
			return;
		}

		// Perform public key handshake with the server
		ServerConnection serverConnection = ClientKeyExchange.performHandshake(client, uuid, DISPLAY_NAME);

		// If the handshake was not successful
		if (serverConnection == null) {
			logger.error("Unable to perform public key handshake with server");
			return;
		}

		// Store the connection information
		CouncilMember.serverConnection = serverConnection;

		// Log that the client is waiting for the network config
		logger.debug("Waiting for network config from server...");

		// Receive the network config from the server
		NetworkConfigMessage configMessage = (NetworkConfigMessage) MessageHandler.receiveMessage(client);

		// If the message does not exist
		if (configMessage == null) {
			logger.error("Unable to parse server message");
			return;
		}

		// Verify that the message is valid
		boolean valid = MessageVerifier.verify(configMessage, serverConnection.publicKey());

		// If the payload is invalid
		if (!valid) {
			logger.error("Unable to verify server response message");
			return;
		}

		// Decrypt the message payload using the client's private key
		boolean decrypted = MessageSecurity.decryptPayload(configMessage);

		// If the payload could not be decrypted
		if (!decrypted) {
			logger.error("Unable to decrypt server response message");
			return;
		}

		// Get the UUID and Config from the message
		String responseUuid = configMessage.getRawReceiverUuid();
		String responseConfig = configMessage.getRawConfig();

		// If the UUID or Config do not exist
		if (responseUuid == null || responseConfig == null) {
			logger.error("Server response message is missing required fields");
			return;
		}

		// Log the UUID the CouncilMember has been assigned
		logger.info("CouncilMember has been assigned the UUID of {}", responseUuid);

		// DEBUG: Log the received network config
		logger.debug("Decrypted Config: {}", responseConfig);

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
