package net.ethandankiw.data.messages;

import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.globals.MessageGlobals;
import net.ethandankiw.data.records.ClientNetworkConfig;

// Stringified Payload Format
// {
//		type: message type
// 		sender: sender uuid,
//		payload: {
//			receiver: receiver uuid
//			config: [
//				{
//					uuid: node uuid
//					host: node host
//					port: node port
//					public_key: base64 encoded SPKI public key
//				},
//			]
//		},
//		timestamp: UNIX timestamp of payload signature
//		signature: base64 encoded payload signature
// }

public class NetworkConfigMessage extends GenericMessage {

	public static final Logger logger = LoggerFactory.getLogger(NetworkConfigMessage.class.getName());


	/**
	 * Constructs a PublicKeyMessage with the given type and sender UUID
	 *
	 * @param type the type of message
	 * @param sender the UUID of the message sender
	 */
	public NetworkConfigMessage(@NotNull MessageType type, @NotNull UUID sender) {
		// Populate the generic message super class
		super(type, sender);
	}

	/**
	 * Set the Node UUID for which this network config is intended
	 * <p></p>
	 * INPUT PARAM SHOULD BE ENCRYPTED
	 */
	public void setReceiverUuid(@NotNull String uuid) {
		this.payload.put(MessageGlobals.MESSAGE_RECEIVER_UUID_KEY, uuid);
	}

	/**
	 * Get the stringifed Node UUID for which this network config is intended
	 *
	 * @return the stringified UUID of the intended receiver, or null if not set
	 */
	public @Nullable String getRawReceiverUuid() {
		return this.payload.get(MessageGlobals.MESSAGE_RECEIVER_UUID_KEY);
	}

	/**
	 * Set the network config payload using a list of client network configurations.
	 * <p></p>
	 * INPUT PARAM SHOULD BE ENCRYPTED
	 */
	public void setConfig(@NotNull String config) {
		// Store the config string in the payload
		this.payload.put(MessageGlobals.MESSAGE_CONFIG_KEY, config);
	}

	/**
	 * Get the network config payload
	 *
	 * @return the network config payload, or null if not set
	 */
	public @Nullable String getRawConfig() {
		return this.payload.get(MessageGlobals.MESSAGE_CONFIG_KEY);
	}
}
