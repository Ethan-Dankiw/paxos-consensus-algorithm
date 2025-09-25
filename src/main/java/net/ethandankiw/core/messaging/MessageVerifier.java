package net.ethandankiw.core.messaging;

import java.time.Instant;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.crypto.KeyManager;
import net.ethandankiw.data.globals.MessageGlobals;
import net.ethandankiw.data.messages.GenericMessage;
import net.ethandankiw.data.messages.PublicKeyMessage;

public class MessageVerifier {

	public static final Logger logger = LoggerFactory.getLogger(MessageVerifier.class);


	private MessageVerifier() {
	}


	/**
	 * Verify the message payload using the signature and timestamp
	 *
	 * @param message the message to verify
	 * @return boolean for if the message has been verified
	 */
	public static boolean verify(@NotNull PublicKeyMessage message) {
		// Get the public key from the payload
		String publicKey = message.getPayloadValue(MessageGlobals.MESSAGE_PUBLIC_KEY_KEY);

		// If the public key does not exist on the payload
		if (publicKey == null) {
			logger.error("Unable to verify message as its public key does not exist");
			return false;
		}

		// Verify the message
		return verify(message, publicKey);
	}


	/**
	 * Verify the message payload using the signature and timestamp
	 *
	 * @param message the message to verify
	 * @param key the public key of the sender
	 * @return boolean for if the message has been verified
	 */
	public static boolean verify(@NotNull GenericMessage message, @NotNull String key) {
		// Serialize the payload
		String payload = MessageSerializer.serializePayload(message.getPayload());

		// Get the signature of the payload
		String signature = message.getSignature();

		// Get the timestamp of the signature
		Long timestamp = message.getTimestamp();

		// If the signature or timestamp do not exist
		if (signature == null || timestamp == null) {
			logger.error("Unable to verify message as its signature or timestamp does not exist");
			return false;
		}

		// Get the current unix timestamp
		long now = Instant.now().getEpochSecond();

		// Calculate how much time elapsed between payload signing and now
		long elapsed = Math.abs(now - timestamp);

		// Check if the elapsed time is greater than what is allowed
		if (elapsed > MessageGlobals.MESSAGE_ALLOWED_CLOCK_SKEW) {
			logger.error("Message has a signature timestamp that is too old");
			return false;
		}

		// Use the key manager to verify if the payload is valid using the signature
		boolean validSignature = KeyManager.verify(payload, signature, key);

		// If the signature is invalid
		if (!validSignature) {
			logger.error("Message has an invalid signature");
			return false;
		}

		// Return true
		return true;
	}
}
