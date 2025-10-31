package net.ethandankiw.core.messaging;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Socket;
import java.security.PublicKey;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.socket.InputStreamUtils;
import net.ethandankiw.core.socket.OutputStreamUtils;
import net.ethandankiw.data.messages.generic.GenericMessage;

public class MessageHandler {

	public static final Logger logger = LoggerFactory.getLogger(MessageHandler.class);


	private MessageHandler() {
	}


	/**
	 * Send a message to a connected socket
	 *
	 * @param message the message to send
	 * @param receiver the socket to send the message to
	 * @return true if the message was sent successfully, false otherwise
	 */
	public static boolean sendMessage(@NotNull GenericMessage message, @NotNull Socket receiver) {
		// Sign the message
		GenericMessage signed = MessageSecurity.signMessage(message);

		// If the message could not be signed
		if (signed == null) {
			logger.error("Unable to send message as it could not be signed");
			return false;
		}

		// Serialize the message
		String serialized = MessageSerializer.serialize(signed);

		// Get the output stream for the client socket
		OutputStream outputStream = OutputStreamUtils.getOutputStream(receiver);

		// If the output stream does not exist
		if (outputStream == null) {
			logger.error("Unable to get output stream for client");
			return false;
		}

		// Write the serialized message to the output stream
		int written = OutputStreamUtils.writeOutputStream(outputStream, serialized);

		// Get the number of bytes in the serialized message
		int messageLength = serialized.getBytes().length;

		// If the number of bytes does not match the serialized message length
		if (written != messageLength) {
			logger.error("Only wrote {}/{} bytes to client", written, messageLength);
			return false;
		}

		// Return success
		return true;
	}


	/**
	 * Receive a message from a connected socket
	 *
	 * @param sender the socket to receive the message from
	 * @return the received message, or null if the message could not be received
	 */
	public static @Nullable GenericMessage receiveMessage(@NotNull Socket sender) {
		// Get the input stream for the client socket
		InputStream inputStream = InputStreamUtils.getInputStream(sender);

		// If the input stream does not exist
		if (inputStream == null) {
			logger.error("Unable to get input stream for receiver");
			return null;
		}

		// Read from the input stream
		String messageString = InputStreamUtils.readInputStream(inputStream);

		// If there is no input data from the client
		if (messageString == null || messageString.isEmpty()) {
			logger.error("No data was sent from the sender");
			return null;
		}

		// Parse the message from the input data
		GenericMessage message = MessageFactory.fromJson(messageString);

		// If the message does not exist
		if (message == null) {
			logger.error("Unable to parse message from sender");
			return null;
		}

		// Return the message
		return message;
	}


	/**
	 * Receive, verify and decrypt a message from a connected socket
	 */
	public static @Nullable GenericMessage receiveMessage(@NotNull Socket sender, @NotNull PublicKey publicKey) {
		// Log that the client is waiting for the network config
		logger.trace("Waiting for message from a sender...");

		// Receive a message
		GenericMessage message = MessageHandler.receiveMessage(sender);

		// If the message could not be received
		if (message == null) {
			logger.error("No message was received");
			return null;
		}

		// Log that the client is decrypting the received message
		logger.trace("Received message from the sender");
		logger.trace("Decrypting received message from the sender...");

		// Safely decrypt the message, by first verifying the message payload
		boolean decrypted = MessageSecurity.decryptMessage(message, publicKey);

		// If the message could not be decrypted
		if (!decrypted) {
			logger.error("Could not decrypt the message");
			return null;
		}

		// Log that the client is decrypting the received message
		logger.trace("Successfully decrypted message from the sender");

		// Return the decrypted message
		return message;
	}
}