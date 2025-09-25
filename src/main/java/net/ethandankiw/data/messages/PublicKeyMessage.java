package net.ethandankiw.data.messages;

import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.globals.MessageGlobals;

// Stringified Payload Format
// {
//		type: message type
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
// PublicKeyMessage message = new PublicKeyMessage(type, senderUUID);
// message.storePayload(displayName, senderPublicKey);
// String messageString = message.stringifyMessage();
// if (messageString == null) { /* Log that the message could not be generated */ }
// /* Write the message string to the socket connection */

public class PublicKeyMessage extends GenericMessage {

	public static final Logger logger = LoggerFactory.getLogger(PublicKeyMessage.class.getName());


	/**
	 * Constructs a PublicKeyMessage with the given type and sender UUID.
	 *
	 * @param type the type of message
	 * @param sender the UUID of the message sender
	 */
	public PublicKeyMessage(@NotNull MessageType type, @NotNull UUID sender) {
		// Populate the generic message super class
		super(type, sender);
	}


	/**
	 * @return the display name of the sender
	 */
	@Nullable
	public String getDisplayName() {
		return this.payload.get(MessageGlobals.MESSAGE_DISPLAY_NAME_KEY);
	}


	/**
	 * Sets the display name of the sender.
	 *
	 * @param name the display name
	 */
	public void setDisplayName(@NotNull String name) {
		this.payload.put(MessageGlobals.MESSAGE_DISPLAY_NAME_KEY, name);
	}


	/**
	 * @return the Base64 (string) public key of the sender
	 */
	@Nullable
	public String getPublicKey() {
		return this.payload.get(MessageGlobals.MESSAGE_PUBLIC_KEY_KEY);
	}


	/**
	 * Sets the Base64-encoded public key of the sender.
	 *
	 * @param publicKey the public key
	 */
	public void setPublicKey(@NotNull String publicKey) {
		this.payload.put(MessageGlobals.MESSAGE_PUBLIC_KEY_KEY, publicKey);
	}

	//	/**
	//	 * Store payload data in the object
	//	 *
	//	 * @param name - Display name of the sender
	//	 * @param publicKey - base64 encoded SPKI public key
	//	 */
	//	public void storePayload(String name, String publicKey) {
	//		// Store the display name on the payload
	//		this.name = name;
	//
	//		// Store the public keys on the payload
	//		this.publicKey = publicKey;
	//	}
	//
	//	/**
	//	 * Store the signature and its associated timestamp in the object
	//	 *
	//	 * @param signature Base64 payload signature
	//	 * @param timestamp Unix timestamp of payload signature
	//	 */
	//	public void storeSignature(@NotNull String signature, @NotNull Long timestamp) {
	//		setSignature(signature);
	//		setTimestamp(timestamp);
	//	}
	//
	//
	//	/**
	//	 * Generate the stringified JSON for the PublicKeyMessage
	//	 *
	//	 * @return stringified PublicKeyMessage in JSON format
	//	 */
	//	public @Nullable String stringifyMessage() {
	//		// Verify that the required fields have been populated before signing payload
	//		boolean populated = this.fieldsPopulatedPreSign();
	//
	//		// If the fields have not been populated
	//		if (!populated) {
	//			logger.error("Cannot generate message as required fields have not been set");
	//			return null;
	//		}
	//
	//		// Attempt to stringify the payload
	//		String payload = this.stringifyPayload();
	//
	//		// If the payload could not be stringified
	//		if (payload == null) {
	//			logger.error("Cannot to sign message payload as stringified payload does not exist to sign");
	//			return null;
	//		}
	//
	//		// Sign the payload
	//		boolean signed = this.signPayload(payload);
	//
	//		// If the payload could not be signed
	//		if (!signed) {
	//			logger.error("Cannot generate message as payload was not signed");
	//			return null;
	//		}
	//
	//		// Verify that the required fields have been populated post payload sign
	//		boolean verified = verifyFieldsPostSign();
	//
	//		// If the required fields post sign were not populated
	//		if (!verified) {
	//			logger.error("Unable to generate message as fields post payload sign were not populated");
	//			return null;
	//		}
	//
	//		// Generate the stringified JSON message
	//		String message = this.stringifyMessage(payload);
	//
	//		// If the message could not be stringified
	//		if (message == null) {
	//			logger.error("Cannot generate message string");
	//			return null;
	//		}
	//
	//		// Return the generated message
	//		return message;
	//	}
	//
	//
	//	/**
	//	 * Sign the payload using the public key
	//	 *
	//	 * @param payload - stringified payload
	//	 * @return boolean for if the sign was successful
	//	 */
	//	private boolean signPayload(@NotNull String payload) {
	//		// Sign the payload using the private key
	//		String signatureHash = KeyManager.sign(payload);
	//
	//		// If the payload signature does not exist
	//		if (signatureHash == null) {
	//			logger.error("Unable to generate payload signature");
	//			return false;
	//		}
	//
	//		// Store the current timestamp of payload signing
	//		this.timestamp = Instant.now()
	//						   .getEpochSecond();
	//
	//		// Store the payload signature
	//		this.signature = signatureHash;
	//
	//		// Return that the payload signing was a success
	//		return true;
	//	}
	//
	//
	//	/**
	//	 * Parse the message payload to populate the display name and public key fields
	//	 *
	//	 * @param messagePayload payload of the message
	//	 * @return boolean for if the fields were set
	//	 */
	//	@Override
	//	public boolean parsePayload(Object messagePayload) {
	//		// If the payload is not a map
	//		if (!(messagePayload instanceof Map<?, ?> payload)) {
	//			logger.error("Unable to parse message payload as it is not a map");
	//			return false;
	//		}
	//
	//		// Get the name of the sender
	//		String nameStr = JsonUtils.getString(payload, "name");
	//
	//		// Get the public key
	//		String publicKeyStr = JsonUtils.getString(payload, "public_key");
	//
	//		// If the payload fields do not exist
	//		if (nameStr == null || publicKeyStr == null) {
	//			logger.error("Required payload fields missing in parsed JSON message");
	//			return false;
	//		}
	//
	//		// If the payload fields do exist, set them and return true
	//		this.name = nameStr;
	//		this.publicKey = publicKeyStr;
	//		return true;
	//	}
	//
	//
	//	/**
	//	 * Stringify the payload
	//	 *
	//	 * @return payload converted to JSON string
	//	 */
	//	public @Nullable String stringifyPayload() {
	//		try {
	//			// Create valid JSON key value pairs for the payload fields
	//			String nameJson = String.format("\"name\": \"%s\"", this.name);
	//			String publicKeyJson = String.format("\"public_key\": \"%s\"", this.publicKey);
	//
	//			// Format the payload into a valid JSON format
	//			return String.format("{%n\t\t%s, %n\t\t%s%n\t}", nameJson, publicKeyJson);
	//		} catch (IllegalFormatException ife) {
	//			logger.error("Unable to format payload: {}", ife.getMessage());
	//			return null;
	//		}
	//	}
	//
	//
	//	/**
	//	 * Stringify the JSON message
	//	 *
	//	 * @param payloadValue - already stringified payload
	//	 * @return message converted to JSON string
	//	 */
	//	private @Nullable String stringifyMessage(@NotNull String payloadValue) {
	//		try {
	//			// Create valid JSON key value pairs for the message fields
	//			String senderJson = String.format("\"sender\": \"%s\"", this.sender);
	//			String payloadJson = String.format("\"payload\": %s", payloadValue);
	//			String timestampJson = String.format("\"timestamp\": %s", this.timestamp);
	//			String signatureJson = String.format("\"signature\": \"%s\"", this.signature);
	//
	//			// Format the message into a valid JSON format
	//			return String.format("{%n\t%s, %n\t%s, %n\t%s, %n\t%s%n}", senderJson, payloadJson, timestampJson, signatureJson);
	//		} catch (IllegalFormatException ife) {
	//			logger.error("Unable to message payload: {}", ife.getMessage());
	//			return null;
	//		}
	//	}
	//
	//
	//	/**
	//	 * Verify that the sender, name and keys fields have been populated before signing the message payload
	//	 *
	//	 * @return boolean for if the required fields have been set
	//	 */
	//	public boolean fieldsPopulatedPreSign() {
	//		// Check if the name field has been set
	//		if (name == null || name.isBlank()) {
	//			logger.error("Name field has not been populated");
	//			return false;
	//		}
	//
	//		// Check if the public key has been set
	//		if (publicKey == null || publicKey.isBlank()) {
	//			logger.error("PublicKey field has not been populated");
	//			return false;
	//		}
	//
	//		// If all fields have been set
	//		return true;
	//	}
	//
	//
	//	/**
	//	 * Verify that the signature and timestamp fields have been populated after signing the message payload
	//	 *
	//	 * @return boolean for if the required fields have been set
	//	 */
	//	private boolean verifyFieldsPostSign() {
	//		// Check if the signature has been set
	//		if (signature == null) {
	//			logger.error("Signature field has not been populated");
	//			return false;
	//		}
	//
	//		// Check if the timestamp has been set
	//		if (timestamp == null) {
	//			logger.error("Timestamp field has not been populated");
	//			return false;
	//		}
	//
	//		// If all the fields have been set
	//		return true;
	//	}
	//
	//
	//	@Override
	//	public MessageType getType() {
	//		return super.getType();
	//	}
	//
	//
	//	@Override
	//	public UUID getSender() {
	//		return super.getSender();
	//	}
	//
	//
	//	@Override
	//	public Long getTimestamp() {
	//		return super.getTimestamp();
	//	}
	//
	//
	//	@Override
	//	public String getSignature() {
	//		return super.getSignature();
	//	}
	//
	//
	//	@Override
	//	protected void setTimestampNow() {
	//		super.setTimestampNow();
	//	}
	//
	//
	//	@Override
	//	protected void setTimestamp(Long timestamp) {
	//		super.setTimestamp(timestamp);
	//	}
	//
	//
	//	@Override
	//	protected void setSignature(String sig) {
	//		super.setSignature(sig);
	//	}
}
