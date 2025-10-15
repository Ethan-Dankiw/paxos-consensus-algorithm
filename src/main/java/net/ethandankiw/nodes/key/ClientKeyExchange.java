package net.ethandankiw.nodes.key;

import java.net.Socket;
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
import net.ethandankiw.data.messages.PublicKeyMessage;
import net.ethandankiw.data.records.ServerConnection;

public class ClientKeyExchange {

	public static final Logger logger = LoggerFactory.getLogger(ClientKeyExchange.class);


	private ClientKeyExchange() {
	}


	/**
	 * Performs the client-side Public Key Handshake (Receives Server Hello, Verifies, Sends Client Hello).
	 *
	 * @param clientSocket The socket connection to the server
	 * @param clientUuid The uuid of the client
	 * @param displayName The display name of the client
	 * @return A completed ServerConnection record on success, or null on failure.
	 */
	public static @Nullable ServerConnection performHandshake(@NotNull Socket clientSocket, @NotNull UUID clientUuid, @NotNull String displayName) {
		// Log that the client is waiting for the server's public key
		logger.info("Performing public key handshake with server");

		// Receive the message from the server that contains it's public key
		PublicKeyMessage serverHello = (PublicKeyMessage) MessageHandler.receiveMessage(clientSocket);

		// If the message does not exist
		if (serverHello == null) {
			logger.error("Server did not send it's public key");
			return null;
		}

		// Log that the client has received the server's public key message
		logger.debug("Client has received the server's public key message");

		// Get the server's public key from the message
		String serverPublicKey = serverHello.getPublicKey();

		// If the server's public key does not exist
		if (serverPublicKey == null) {
			logger.error("Server's public key does not exist");
			return null;
		}

		// Log that the message is being verified
		logger.trace("Verifying the server's message...");

		// Verify the message from the server
		boolean validServerHello = MessageVerifier.verify(serverHello, serverPublicKey);

		// If the message is invalid
		if (!validServerHello) {
			logger.error("Unable to verify server hello message");
			return null;
		}

		// Log that the message has been verified
		logger.debug("Successfully verified server's public key");

		// Get the base64 encoded public key
		String publicKey = KeyManager.getEncodedPublicKey();

		// If the public key does not exist
		if (publicKey == null) {
			logger.error("Client's public key does not exist");
			return null;
		}

		// Log that the client is responding with its public key
		logger.trace("Sending client's public key to the server...");

		// Create a new message object for the public key
		PublicKeyMessage clientHello = new PublicKeyMessage(MessageType.CLIENT_HELLO, clientUuid);

		// Store the display name and public key on the payload
		clientHello.setDisplayName(displayName);
		clientHello.setPublicKey(publicKey);

		// Send the client hello to the server
		boolean messageSent = MessageHandler.sendMessage(clientHello, clientSocket);

		// If the message could not be sent
		if (!messageSent) {
			logger.error("PublicKeyMessage could not be sent to the server");
			return null;
		}

		// Log that the client has sent its public key to the server
		logger.debug("Client's public key has been sent to the server");

		// Get the server's display name and uuid
		UUID serverUuid = serverHello.getSender();
		String serverDisplayName = serverHello.getDisplayName();

		// Log that the handshake was a success
		logger.info("Handshake successfully performed");
		logger.info("Connected to {} ({})", serverDisplayName, serverUuid);

		// Return the connection information for the server
		assert serverDisplayName != null;
		return new ServerConnection(serverUuid, serverDisplayName, serverPublicKey);
	}
}
