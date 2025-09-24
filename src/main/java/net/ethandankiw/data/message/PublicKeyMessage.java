package net.ethandankiw.data.message;

import java.time.Instant;
import java.util.IllegalFormatException;
import java.util.Map;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.managers.KeyManager;
import net.ethandankiw.parser.json.JsonParser;
import net.ethandankiw.utils.JsonUtils;
import net.ethandankiw.utils.UuidUtils;

// Stringified Payload Format
// {
// 		sender: sender uuid,
//		payload: {
//			name: server display name
//			public_key: base64 encoded SPKI public key
//			encrypted_public_key: base64 encoded SPKI public key encrypted using SPKI private key
//		},
//		timestamp: UNIX timestamp of payload signature
//		signature: base64 encoded payload signature
// }

// Steps for create a message
//
// PublicKeyMessage message = new PublicKeyMessage(senderUUID);
// message.storePayload(displayName, senderPublicKey);
// String messageString = message.stringifyMessage();
// if (messageString == null) { /* Log that the message could not be generated */ }
// /* Write the message string to the socket connection */

public class PublicKeyMessage {

	public static final Logger logger = LoggerFactory.getLogger(PublicKeyMessage.class.getName());

	// Define the origin UUID of the sender
	private final UUID sender;

	// Define the display name of the sender
	private String name;

	// Define the public key
	private String publicKey;

	// Define the UNIX timestamp of payload signature
	private Long timestamp;

	// Define the payload signature
	private String signature;


	// Public constructor
	public PublicKeyMessage(@NotNull UUID sender) {
		// Store the sender of the message
		this.sender = sender;
	}

	/**
	 * Create a new {@link PublicKeyMessage} instance from a JSON string.
	 * <p>
	 * This method delegates JSON parsing to {@link JsonParser}
	 * and then uses {@link JsonUtils} to safely extract the expected fields.
	 * <p>
	 * If any required field is missing or of the wrong type, an error is logged and {@code null} is returned.
	 *
	 * @param messageStr the stringified JSON representation of a public key message
	 * @return a populated {@link PublicKeyMessage}, or {@code null} if the input is invalid
	 */
	public static @Nullable PublicKeyMessage from(@NotNull String messageStr) {
		// Parse the message into JSON
		Object parsed = JsonParser.parseString(messageStr);

		// If the string could not be parsed
		if (!(parsed instanceof Map<?,?> json)) {
			logger.error("Parsed JSON message does not contain a key-value map");
			return null;
		}

		// Get the sender from the JSON object
		String sender = JsonUtils.getString(json, "sender");

		// Get the timestamp from the JSON object
		Long timestamp = JsonUtils.getLong(json, "timestamp");

		// Get the signature from the JSON object
		String signature = JsonUtils.getString(json, "signature");

		// Get the payload object from the JSON object
		Map<String,Object> payload = JsonUtils.getMap(json, "payload");

		// If the top-level fields do not exist
		if (sender == null || timestamp == null || signature == null || payload == null) {
			logger.error("Required fields missing in parsed JSON message");
			return null;
		}

		// Get the name of the sender
		String name = JsonUtils.getString(payload, "name");

		// Get the public key
		String publicKey = JsonUtils.getString(payload, "public_key");

		// If the payload fields do not exist
		if (name == null || publicKey == null) {
			logger.error("Required payload fields missing in parsed JSON message");
			return null;
		}

		// Convert the sender UUID to a UUID object
		UUID uuid = UuidUtils.generateFrom(sender);

		// If the sender UUID cannot be parsed into a valid UUID object
		if (uuid == null) {
			logger.error("Sender UUID has an invalid format");
			return null;
		}

		// Create a new PublicKeyMessage object
		PublicKeyMessage message = new PublicKeyMessage(uuid);

		// Store parsed values on the message object
		message.signature = signature;
		message.timestamp = timestamp;
		message.name = name;
		message.publicKey = publicKey;

		// Return the message object
		return message;
	}


	/**
	 * Store payload data in the object
	 *
	 * @param name - Display name of the sender
	 * @param publicKey - base64 encoded SPKI public key
	 */
	public void storePayload(String name, String publicKey) {
		// Store the display name on the payload
		this.name = name;

		// Store the public keys on the payload
		this.publicKey = publicKey;
	}


	/**
	 * Generate the stringified JSON for the PublicKeyMessage
	 *
	 * @return stringified PublicKeyMessage in JSON format
	 */
	public @Nullable String stringifyMessage() {
		// Verify that the required fields have been populated before signing payload
		boolean populated = this.fieldsPopulatedPreSign();

		// If the fields have not been populated
		if (!populated) {
			logger.error("Cannot generate message as required fields have not been set");
			return null;
		}

		// Attempt to stringify the payload
		String payload = this.stringifyPayload();

		// If the payload could not be stringified
		if (payload == null) {
			logger.error("Cannot to sign message payload as stringified payload does not exist to sign");
			return null;
		}

		// Sign the payload
		boolean signed = this.signPayload(payload);

		// If the payload could not be signed
		if (!signed) {
			logger.error("Cannot generate message as payload was not signed");
			return null;
		}

		// Verify that the required fields have been populated post payload sign
		boolean verified = verifyFieldsPostSign();

		// If the required fields post sign were not populated
		if (!verified) {
			logger.error("Unable to generate message as fields post payload sign were not populated");
			return null;
		}

		// Generate the stringified JSON message
		String message = this.stringifyMessage(payload);

		// If the message could not be stringified
		if (message == null) {
			logger.error("Cannot generate message string");
			return null;
		}

		// Return the generated message
		return message;
	}


	/**
	 * Sign the payload using the public key
	 *
	 * @param payload - stringified payload
	 * @return boolean for if the sign was successful
	 */
	private boolean signPayload(@NotNull String payload) {
		// Sign the payload using the private key
		String signatureHash = KeyManager.sign(payload);

		// If the payload signature does not exist
		if (signatureHash == null) {
			logger.error("Unable to generate payload signature");
			return false;
		}

		// Store the current timestamp of payload signing
		this.timestamp = Instant.now()
						   .getEpochSecond();

		// Store the payload signature
		this.signature = signatureHash;

		// Return that the payload signing was a success
		return true;
	}


	/**
	 * Stringify the payload
	 *
	 * @return payload converted to JSON string
	 */
	public @Nullable String stringifyPayload() {
		try {
			// Create valid JSON key value pairs for the payload fields
			String nameJson = String.format("\"name\": \"%s\"", this.name);
			String publicKeyJson = String.format("\"public_key\": \"%s\"", this.publicKey);

			// Format the payload into a valid JSON format
			return String.format("{%n\t\t%s, %n\t\t%s%n\t}", nameJson, publicKeyJson);
		} catch (IllegalFormatException ife) {
			logger.error("Unable to format payload: {}", ife.getMessage());
			return null;
		}
	}


	/**
	 * Stringify the JSON message
	 *
	 * @param payloadValue - already stringified payload
	 * @return message converted to JSON string
	 */
	private @Nullable String stringifyMessage(@NotNull String payloadValue) {
		try {
			// Create valid JSON key value pairs for the message fields
			String senderJson = String.format("\"sender\": \"%s\"", this.sender);
			String payloadJson = String.format("\"payload\": %s", payloadValue);
			String timestampJson = String.format("\"timestamp\": %s", this.timestamp);
			String signatureJson = String.format("\"signature\": \"%s\"", this.signature);

			// Format the message into a valid JSON format
			return String.format("{%n\t%s, %n\t%s, %n\t%s, %n\t%s%n}", senderJson, payloadJson, timestampJson, signatureJson);
		} catch (IllegalFormatException ife) {
			logger.error("Unable to message payload: {}", ife.getMessage());
			return null;
		}
	}


	/**
	 * Verify that the sender, name and keys fields have been populated before signing the message payload
	 *
	 * @return boolean for if the required fields have been set
	 */
	public boolean fieldsPopulatedPreSign() {
		// Check if the name field has been set
		if (name == null || name.isBlank()) {
			logger.error("Name field has not been populated");
			return false;
		}

		// Check if the public key has been set
		if (publicKey == null || publicKey.isBlank()) {
			logger.error("PublicKey field has not been populated");
			return false;
		}

		// If all fields have been set
		return true;
	}


	/**
	 * Verify that the signature and timestamp fields have been populated after signing the message payload
	 *
	 * @return boolean for if the required fields have been set
	 */
	private boolean verifyFieldsPostSign() {
		// Check if the signature has been set
		if (signature == null) {
			logger.error("Signature field has not been populated");
			return false;
		}

		// Check if the timestamp has been set
		if (timestamp == null) {
			logger.error("Timestamp field has not been populated");
			return false;
		}

		// If all the fields have been set
		return true;
	}


	public String getPublicKey() {
		return publicKey;
	}


	public String getSignature() {
		return signature;
	}
}
