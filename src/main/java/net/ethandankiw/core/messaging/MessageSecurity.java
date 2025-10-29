package net.ethandankiw.core.messaging;

import java.security.PublicKey;
import java.time.Instant;
import java.util.Map;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.crypto.KeyManager;
import net.ethandankiw.data.messages.generic.GenericMessage;
import net.ethandankiw.data.records.message.MessageSignature;

public class MessageSecurity {

	public static final Logger logger = LoggerFactory.getLogger(MessageSecurity.class);


	private MessageSecurity() {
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
		return signData(payload);
	}


	/**
	 * Sign the given data string
	 *
	 * @param data the data string to sign
	 * @return a MessageSignature containing the signature and timestamp, or null if signing failed
	 */
	public static @Nullable MessageSignature signData(@NotNull String data) {
		// Attempt to sign the data using the publicKey manager
		String signature = KeyManager.sign(data);

		// If the data could not be signed
		if (signature == null) {
			logger.error("Unable to sign the data");
			return null;
		}

		// Get the Unix timestamp of the data signing
		Long timestamp = System.currentTimeMillis();

		// Return a map entry for the signature and timestamp
		return new MessageSignature(signature, timestamp);
	}


	/**
	 * Sign a message
	 *
	 * @param message the message to sign
	 * @return the signed message, or null if signing failed
	 */
	public static @Nullable GenericMessage signMessage(@NotNull GenericMessage message) {
		// Sign the payload
		MessageSignature signed = signPayload(message);

		// If the message could not be signed
		if (signed == null) {
			logger.error("Unable to sign the message");
			return null;
		}

		// Set the timestamp and signature in the message
		message.setTimestamp(signed.timestamp());
		message.setSignature(signed.signature());

		// Return the signed message
		return message;
	}


	/**
	 * Encrypt all the values in a message payload
	 *
	 * @param message the message to encrypt the payload of
	 * @param publicKey the Base64-encoded public key to encrypt the payload with
	 * @return true if the payload was successfully encrypted, false otherwise
	 */
	public static boolean encryptPayload(@NotNull GenericMessage message, @NotNull PublicKey publicKey) {
		// Get the message payload
		Map<String, String> payload = message.getPayload();

		// For each entry in the payload
		for (Map.Entry<String, String> entry : payload.entrySet()) {
			// Encrypt the value
			String encryptedValue = KeyManager.encrypt(publicKey, entry.getValue());

			// If the value could not be encrypted
			if (encryptedValue == null) {
				logger.error("Unable to encrypt payload value for publicKey: {}", entry.getKey());
				return false;
			}

			// Set the encrypted value in the payload
			entry.setValue(encryptedValue);
		}

		// Return that the encryption was successful
		return true;
	}


	/**
	 * Decrypt all the values in a message payload
	 *
	 * @param message the message to decrypt the payload of
	 * @return true if the payload was successfully decrypted, false otherwise
	 */
	public static boolean decryptPayload(@NotNull GenericMessage message) {
		// Get the message payload
		Map<String, String> payload = message.getPayload();

		// For each entry in the payload
		for (Map.Entry<String, String> entry : payload.entrySet()) {
			// Decrypt the value
			String decryptedValue = KeyManager.decrypt(entry.getValue());

			// If the value could not be decrypted
			if (decryptedValue == null) {
				logger.error("Unable to decrypt payload value for publicKey: {}", entry.getKey());
				return false;
			}

			// Set the decrypted value in the payload
			entry.setValue(decryptedValue);
		}

		// Return that the decryption was successful
		return true;
	}


	/**
	 * Verify and decrypt a message
	 *
	 * @param message the message to verify and decrypt
	 * @param publicKey the key used to verify the payload signature
	 * @return boolean for if the message could be verified and decrypted
	 */
	public static boolean decryptMessage(@NotNull GenericMessage message, @NotNull PublicKey publicKey) {
		// Verify the message
		boolean verified = MessageVerifier.verify(message, publicKey);

		// If the message could not be verified
		if (!verified) {
			logger.error("Message could not be verified");
			return false;
		}

		// Decrypt the message payload
		boolean decrypted = MessageSecurity.decryptPayload(message);

		// If the message payload could not decrypted
		if (!decrypted) {
			logger.error("Message could not be decrypted");
			return false;
		}

		// Return decryption success
		return true;
	}
}