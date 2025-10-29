package net.ethandankiw.nodes.handshake;

import java.net.Socket;
import java.security.PublicKey;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.crypto.KeyManager;
import net.ethandankiw.core.messaging.MessageHandler;
import net.ethandankiw.core.messaging.MessageVerifier;
import net.ethandankiw.core.utils.UuidUtils;
import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.messages.handshake.PublicKeyMessage;
import net.ethandankiw.data.records.client.ClientConnection;
import net.ethandankiw.nodes.server.NameServer;

public class ServerKeyHandshake {

	public static final Logger logger = LoggerFactory.getLogger(ServerKeyHandshake.class);


	private ServerKeyHandshake() {
	}


	/**
	 * Performs the server-side Public Key Handshake (Server Hello, Client Hello, Verification).
	 *
	 * @param clientSocket The newly accepted client socket.
	 * @return A completed ClientConnection record on success, or null on failure.
	 */
	public static @Nullable ClientConnection performHandshake(@NotNull Socket clientSocket) {
		// Log that the client is waiting for the server's public key
		logger.info("Performing public key handshake with client");

		// Get the base64 encoded public key
		String serverPublicKey = KeyManager.getEncodedPublicKey();

		// If the public key does not exist
		if (serverPublicKey == null) {
			logger.error("Base64 encoded server public key does not exist");
			return null;
		}

		// Get the info of the server
		UUID serverUuid = NameServer.configManager.getServerUuid();
		String serverName = NameServer.configManager.getName();

		// Generate a UUID for the client
		UUID clientUuid = UuidUtils.generate();

		// Log that the client has connected
		logger.info("Client has been assigned the UUID: {}", clientUuid);

		// Create a new message object for the public key
		PublicKeyMessage serverHello = new PublicKeyMessage(serverUuid, clientUuid);

		// Store the display name and public key on the payload
		serverHello.setDisplayName(serverName);
		serverHello.setPublicKey(serverPublicKey);

		// Log that the server hello is being sent to the client
		logger.trace("Sending server's public key to the client");

		// Send the message to the client
		boolean messageSent = MessageHandler.sendMessage(serverHello, clientSocket);

		// If the message could not be sent
		if (!messageSent) {
			logger.error("PublicKeyMessage could not be sent to the client");
			return null;
		}

		// Log that the Server's hello has been sent to the client
		logger.debug("Server's public key has been sent to the client");
		logger.trace("Waiting for the client's public key...");

		// Get the response from the client
		PublicKeyMessage clientHello = (PublicKeyMessage) MessageHandler.receiveMessage(clientSocket);

		// If the message does not exist
		if (clientHello == null) {
			logger.error("Unable to parse client message");
			return null;
		}

		// Log that the server has received the client's public key message
		logger.debug("Server has received the client's public key message");

		// Get the client's public key from the message
		String clientPublicKey = clientHello.getPublicKey();

		// If the client's public key does not exist
		if (clientPublicKey == null) {
			logger.error("Client's public key does not exist");
			return null;
		}

		// Parse the string into a public key
		PublicKey key = KeyManager.parsePublicKeyString(clientPublicKey);

		// If the key could not be parsed
		if (key == null) {
			logger.error("Unable to parse server's public key");
			return null;
		}

		// Get the client's display name from the message
		String displayName = clientHello.getDisplayName();

		// If the display name does not exist
		if (displayName == null) {
			logger.error("Client's display name does not exist");
			return null;
		}

		// Log that the client's message is being verified
		logger.trace("Verifying the client's message...");

		// Verify that the message is valid
		boolean valid = MessageVerifier.verify(clientHello, key);

		// If the payload is invalid
		if (!valid) {
			logger.error("Unable to verify client message");
			return null;
		}

		// Log that the message has been verified
		logger.debug("Successfully verified client's public key");
		logger.info("Handshake successfully performed");

		// Return the connection information for the client
		return new ClientConnection(clientUuid, displayName, clientSocket, key);
	}
}
