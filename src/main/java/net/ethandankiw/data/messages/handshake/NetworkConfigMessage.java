package net.ethandankiw.data.messages.handshake;

import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.globals.MessageGlobals;
import net.ethandankiw.data.messages.generic.GenericMessage;

// Stringified Payload Format
// {
//		type: message type
// 		sender: sender uuid,
// 		receiver: receiver uuid,
//		payload: {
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
	 * Constructs a NetworkConfigMessage with the given type and sender UUID
	 *
	 * @param sender the UUID of the message sender
	 */
	public NetworkConfigMessage(@NotNull UUID sender, @NotNull UUID receiver) {
		// Populate the generic message super class
		super(MessageType.NETWORK_CONFIG, sender, receiver);
	}


	/**
	 * Set the network config payload using a list of client network configurations.
	 * <p></p>
	 * INPUT PARAM SHOULD BE ENCRYPTED
	 */
	public void setConfig(@NotNull String config) {
		// Store the config string in the payload
		setPayloadValue(MessageGlobals.CONFIG_KEY, config);
	}


	/**
	 * Get the network config payload
	 *
	 * @return the network config payload, or null if not set
	 */
	public @Nullable String getRawConfig() {
		return getPayloadValue(MessageGlobals.CONFIG_KEY);
	}
}