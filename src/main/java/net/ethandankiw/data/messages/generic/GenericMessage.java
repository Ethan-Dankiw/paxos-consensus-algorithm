package net.ethandankiw.data.messages.generic;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import net.ethandankiw.data.enums.MessageType;

// Stringified Payload Format
// {
//		type: message type
// 		sender: sender uuid,
// 		receiver: receiver uuid,
//		payload: {
//			...
//		},
//		timestamp: UNIX timestamp of payload signature
//		signature: base64 encoded payload signature
// }

/**
 * Base class for all network messages.
 * <p>
 * Contains common envelope fields (sender, timestamp, signature, type) and hooks for payload
 * serialisation/deserialisation.
 */
@SuppressWarnings("ClassWithoutLogger")
public abstract class GenericMessage {

	// Message type, e.g. CLIENT_HELLO, SERVER_HELLO
	@NotNull private final MessageType type;

	// UUID of the sender
	@NotNull private final UUID sender;

	// UUID of the receiver
	@NotNull private final UUID receiver;

	// Define the payload of the message
	@NotNull Map<String, String> payload;

	// Unix timestamp for when the payload is signed
	@Nullable private Long timestamp;

	// Base64 encoded payload signature
	@Nullable private String signature;


	/**
	 * Constructs a GenericMessage with the given type and sender.
	 *
	 * @param type the type of message
	 * @param sender the UUID of the message sender
	 */
	protected GenericMessage(@NotNull MessageType type, @NotNull UUID sender, @NotNull UUID receiver) {
		// Store the message type
		this.type = type;

		// Store the UUID of the sender
		this.sender = sender;

		// Store the UUID of the receiver
		this.receiver = receiver;

		// Create the payload map
		this.payload = new HashMap<>();
	}


	/**
	 * Store payload information during message parsing
	 *
	 * @param payload publicKey-value map for the message payload
	 * @param signature signature of the payload
	 * @param timestamp timestamp the signature was made
	 */
	public void storePayloadInfo(@NotNull Map<String, String> payload, @NotNull String signature, @NotNull Long timestamp) {
		this.payload.putAll(payload);
		this.timestamp = timestamp;
		this.signature = signature;
	}


	/**
	 * @return the type of this message
	 */
	@NotNull
	public MessageType getType() {
		return this.type;
	}


	/**
	 * @return the UUID of the sender
	 */
	@NotNull
	public UUID getSender() {
		return this.sender;
	}


	/**
	 * @return the UUID of the receiver
	 */
	@NotNull
	public UUID getReceiver() {
		return this.receiver;
	}


	/**
	 * @return the Unix timestamp when the message was signed
	 */
	@Nullable
	public Long getTimestamp() {
		return this.timestamp;
	}


	/**
	 * Sets the timestamp of the message.
	 *
	 * @param timestamp Unix timestamp
	 */
	public void setTimestamp(@NotNull Long timestamp) {
		this.timestamp = timestamp;
	}


	/**
	 * @return the Base64-encoded signature of the payload
	 */
	@Nullable
	public String getSignature() {
		return this.signature;
	}


	/**
	 * Sets the Base64-encoded payload signature.
	 *
	 * @param signature signature string
	 */
	public void setSignature(@NotNull String signature) {
		this.signature = signature;
	}


	/**
	 * @return the payload
	 */
	@NotNull
	public Map<String, String> getPayload() {
		return this.payload;
	}


	/**
	 * Store the entire payload map
	 *
	 * @param payload publicKey-value map for the message payload
	 */
	public void setPayload(@NotNull Map<String, String> payload) {
		this.payload = payload;
	}


	/**
	 * @return a value from the payload
	 */
	@Nullable
	public String getPayloadValue(@NotNull String key) {
		return this.payload.get(key);
	}


	/**
	 * Stores a publicKey-value pair in the payload
	 *
	 * @param key JSON publicKey
	 * @param value JSON value
	 */
	protected void setPayloadValue(@NotNull String key, @NotNull String value) {
		this.payload.put(key, value);
	}
}
