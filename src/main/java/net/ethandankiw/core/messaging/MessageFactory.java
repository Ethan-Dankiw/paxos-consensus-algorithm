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
import net.ethandankiw.data.messages.generic.GenericMessage;
import net.ethandankiw.data.messages.handshake.NetworkConfigMessage;
import net.ethandankiw.data.messages.handshake.PublicKeyMessage;
import net.ethandankiw.data.messages.heartbeat.HeartbeatRequest;
import net.ethandankiw.data.messages.heartbeat.HeartbeatSuccess;
import net.ethandankiw.data.messages.paxos.PaxosAcceptMessage;
import net.ethandankiw.data.messages.paxos.PaxosAcceptedMessage;
import net.ethandankiw.data.messages.paxos.PaxosAnnounceMessage;
import net.ethandankiw.data.messages.paxos.PaxosElectMessage;
import net.ethandankiw.data.messages.paxos.PaxosPrepareMessage;
import net.ethandankiw.data.messages.paxos.PaxosPromiseMessage;
import net.ethandankiw.data.messages.paxos.PaxosRejectMessage;

public class MessageFactory {

	public static final Logger logger = LoggerFactory.getLogger(MessageFactory.class);


	private MessageFactory() {
	}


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
		String typeString = JsonUtils.getString(json, MessageGlobals.TYPE_KEY);

		// Get the sender from the JSON object
		String sender = JsonUtils.getString(json, MessageGlobals.SENDER_KEY);

		// Get the receiver from the JSON object
		String receiver = JsonUtils.getString(json, MessageGlobals.RECEIVER_KEY);

		// Get the timestamp from the JSON object
		Long timestamp = JsonUtils.getLong(json, MessageGlobals.TIMESTAMP_KEY);

		// Get the signature from the JSON object
		String signature = JsonUtils.getString(json, MessageGlobals.SIGNATURE_KEY);

		// Get the payload object from the JSON object
		Map<String, String> payload = JsonUtils.getMap(json, MessageGlobals.PAYLOAD_KEY);

		// If the top-level fields do not exist
		if (typeString == null || sender == null || timestamp == null || signature == null || payload == null) {
			logger.error("Required fields missing in parsed JSON message");
			return null;
		}

		// Convert the sender UUID to a UUID object
		UUID serverUuid = UuidUtils.generateFrom(sender);

		// If the sender UUID cannot be parsed into a valid UUID object
		if (serverUuid == null) {
			logger.error("Sender UUID has an invalid format");
			return null;
		}

		// Convert the receiver UUID to a UUID object
		UUID receiverUuid = UuidUtils.generateFrom(receiver);

		// If the receiver UUID cannot be parsed into a valid UUID object
		if (receiverUuid == null) {
			logger.error("Receiver UUID has an invalid format");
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
			case PUBLIC_KEY_HANDSHAKE -> message = new PublicKeyMessage(serverUuid, receiverUuid);
			case HEARTBEAT_REQUEST -> message = new HeartbeatRequest(serverUuid, receiverUuid);
			case HEARTBEAT_SUCCESS -> message = new HeartbeatSuccess(serverUuid, receiverUuid);
			case NETWORK_CONFIG -> message = new NetworkConfigMessage(serverUuid, receiverUuid);
			case PAXOS_ELECT_CLIENT -> message = new PaxosElectMessage(serverUuid, receiverUuid);
			case PAXOS_PREPARE -> message = new PaxosPrepareMessage(serverUuid, receiverUuid);
			case PAXOS_PROMISE -> message = new PaxosPromiseMessage(serverUuid, receiverUuid);
			case PAXOS_ACCEPT -> message = new PaxosAcceptMessage(serverUuid, receiverUuid);
			case PAXOS_REJECT -> message = new PaxosRejectMessage(serverUuid, receiverUuid);
			case PAXOS_ACCEPTED -> message = new PaxosAcceptedMessage(serverUuid, receiverUuid);
			case PAXOS_ANNOUNCE -> message = new PaxosAnnounceMessage(serverUuid, receiverUuid);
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