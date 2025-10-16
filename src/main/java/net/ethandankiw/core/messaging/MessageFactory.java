package net.ethandankiw.core.messaging;

import java.util.Map;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.parser.json.JsonParser;
import net.ethandankiw.core.utils.JsonUtils;
import net.ethandankiw.core.utils.UuidUtils;
import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.globals.MessageGlobals;
import net.ethandankiw.data.messages.GenericMessage;
import net.ethandankiw.data.messages.NetworkConfigMessage;
import net.ethandankiw.data.messages.PublicKeyMessage;

public class MessageFactory {

	public static final Logger logger = LoggerFactory.getLogger(MessageFactory.class);


	private MessageFactory() {
	}


	@SuppressWarnings("RedundantLabeledSwitchRuleCodeBlock")
	public static @Nullable GenericMessage fromJson(@NotNull String jsonString) {
		// Create a json parser
		JsonParser parser = new JsonParser();

		// Parse the message into JSON
		Object parsedJson = parser.parse(jsonString);

		// If the string could not be parsed
		if (!(parsedJson instanceof Map<?, ?> json)) {
			logger.error("Parsed JSON message does not contain a key-value map");
			return null;
		}

		// Get the message type from the JSON object
		String typeString = JsonUtils.getString(json, MessageGlobals.MESSAGE_TYPE_KEY);

		// Get the sender from the JSON object
		String sender = JsonUtils.getString(json, MessageGlobals.MESSAGE_SENDER_KEY);

		// Get the timestamp from the JSON object
		Long timestamp = JsonUtils.getLong(json, MessageGlobals.MESSAGE_TIMESTAMP_KEY);

		// Get the signature from the JSON object
		String signature = JsonUtils.getString(json, MessageGlobals.MESSAGE_SIGNATURE_KEY);

		// Get the payload object from the JSON object
		Map<String, String> payload = JsonUtils.getMap(json, MessageGlobals.MESSAGE_PAYLOAD_KEY);

		// If the top-level fields do not exist
		if (typeString == null || sender == null || timestamp == null || signature == null || payload == null) {
			logger.error("Required fields missing in parsed JSON message");
			return null;
		}

		// Convert the sender UUID to a UUID object
		UUID uuid = UuidUtils.generateFrom(sender);

		// If the sender UUID cannot be parsed into a valid UUID object
		if (uuid == null) {
			logger.error("Sender UUID has an invalid format");
			return null;
		}

		// Define the message type
		MessageType type;

		try {
			// Convert the message type to an enum
			type = MessageType.valueOf(typeString);
		} catch (IllegalArgumentException iae) {
			logger.error("Unable to create message from JSON as message type is invalid");
			return null;
		}

		// Create a generic message to populate its fields
		GenericMessage message;

		// Create the message based on its type
		switch (type) {
			case CLIENT_HELLO, SERVER_HELLO -> {
				// Create a new PublicKeyMessage object
				message = new PublicKeyMessage(type, uuid);
			}
			case NETWORK_CONFIG -> {
				// Create a new NetworkConfigMessage object
				message = new NetworkConfigMessage(type, uuid);
			}
			default -> {
				logger.error("Unknown message type");
				return null;
			}
		}

		// Store payload information on the message object
		message.storePayloadInfo(payload, signature, timestamp);

		// Return the parsed message
		return message;
	}
}
