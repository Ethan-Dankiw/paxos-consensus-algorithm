package net.ethandankiw.core.messaging;

import java.io.OutputStream;
import java.net.Socket;
import java.time.Instant;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.crypto.KeyManager;
import net.ethandankiw.core.socket.OutputStreamUtils;
import net.ethandankiw.data.messages.GenericMessage;
import net.ethandankiw.data.records.MessageSignature;

public class MessageSigner {

	public static final Logger logger = LoggerFactory.getLogger(MessageSigner.class);


	private MessageSigner() {
	}


	/**
	 * Sign the payload of a generic message
	 *
	 * @param message the generic message to sign the payload of
	 * @return a MessageSignature containing the signature and timestamp, or null if signing failed
	 */
	public static @Nullable MessageSignature signPayload(@NotNull GenericMessage message) {
		// Serialize the message payload
		String payload = MessageSerializer.serializePayload(message.getPayload());

		// Sign the payload
		return sign(payload);
	}


	/**
	 * Sign the given data string
	 *
	 * @param data the data string to sign
	 * @return a MessageSignature containing the signature and timestamp, or null if signing failed
	 */
	public static @Nullable MessageSignature sign(@NotNull String data) {
		// Attempt to sign the data using the key manager
		String signature = KeyManager.sign(data);

		// If the data could not be signed
		if (signature == null) {
			logger.error("Unable to sign the data");
			return null;
		}

		// Get the Unix timestamp of the data signing
		Long timestamp = Instant.now().getEpochSecond();

		// Return a map entry for the signature and timestamp
		return new MessageSignature(signature, timestamp);
	}

	/**
	 * Sign and send a message to a client socket
	 */
	public static boolean signAndSendMessage(@NotNull GenericMessage message, @NotNull Socket client) {
		// Serialise the payload
		String payload = MessageSerializer.serializePayload(message.getPayload());

		// Sign the payload
		MessageSignature signed = MessageSigner.sign(payload);

		// If the message could not be signed
		if (signed == null) {
			logger.error("Unable to sign the network config message for client");
			return false;
		}

		// Set the timestamp and signature in the message
		message.setTimestamp(signed.timestamp());
		message.setSignature(signed.signature());

		// Serialize the message
		String serialized = MessageSerializer.serialize(message);

		// Get the output stream for the client socket
		OutputStream output = OutputStreamUtils.getOutputStream(client);

		// If the output stream does not exist
		if (output == null) {
			logger.error("Unable to get output stream for client");
			return false;
		}

		// Write the serialized message to the output stream
		int written = OutputStreamUtils.writeOutputStream(output, serialized);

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
}

