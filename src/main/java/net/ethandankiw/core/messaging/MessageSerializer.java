package net.ethandankiw.core.messaging;

import java.util.Map;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.globals.MessageGlobals;
import net.ethandankiw.data.messages.GenericMessage;

public class MessageSerializer {

	public static final Logger logger = LoggerFactory.getLogger(MessageSerializer.class);


	private MessageSerializer() {
	}


	/**
	 * Serializes a message object into stringified JSON
	 *
	 * @param message the message to serialize
	 * @return the serialized message in JSON format
	 */
	public static @NotNull String serialize(@NotNull GenericMessage message) {
		// Create a string builder for the serialized
		StringBuilder builder = new StringBuilder();

		// Add the opening brace
		builder.append("{");

		// Add the type of the message
		builder.append(String.format("\"%s\":\"%s\",", MessageGlobals.MESSAGE_TYPE_KEY, message.getType()));

		// Add the sender UUID
		builder.append(String.format("\"%s\":\"%s\",", MessageGlobals.MESSAGE_SENDER_KEY, message.getSender()));

		// Add the payload
		builder.append(serializePayload(message.getPayload()));
		builder.append(",");

		// Add the payload signature
		builder.append(String.format("\"%s\":%s", MessageGlobals.MESSAGE_SIGNATURE_KEY, message.getSignature()));

		// Add the payload signature timestamp
		builder.append(String.format("\"%s\":%d,", MessageGlobals.MESSAGE_TIMESTAMP_KEY, message.getTimestamp()));

		// Add the closing brace
		builder.append("}");

		// Return the stringified message
		return builder.toString();
	}

	/**
	 * Serialize a message payload into a stringified JSON object
	 *
	 * @param payload the payload to serialize
	 * @return the serialized payload in JSON format
	 */
	public static @NotNull String serializePayload(@NotNull Map<String, String> payload) {
		// Create a new string builder
		StringBuilder builder = new StringBuilder();

		// Add the payload key
		builder.append(String.format("\"%s\":", MessageGlobals.MESSAGE_PAYLOAD_KEY));

		// Add the payload value
		builder.append("{");
		for (Map.Entry<String, String> entry : payload.entrySet()) {
			builder.append(String.format("\"%s\":\"%s\",", entry.getKey(), entry.getValue()));
		}
		builder.append("}");

		// Return the serialized payload
		return builder.toString();
	}
}
