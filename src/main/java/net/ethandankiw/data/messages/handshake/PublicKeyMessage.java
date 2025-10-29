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
//			name: sender display name
//			public_key: base64 encoded SPKI public key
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
	 * @param sender the UUID of the message sender
	 */
	public PublicKeyMessage(@NotNull UUID sender, @NotNull UUID receiver) {
		// Populate the generic message super class
		super(MessageType.PUBLIC_KEY_HANDSHAKE, sender, receiver);
	}


	/**
	 * @return the display name of the sender
	 */
	@Nullable
	public String getDisplayName() {
		return getPayloadValue(MessageGlobals.DISPLAY_NAME_KEY);
	}


	/**
	 * Sets the display name of the sender.
	 *
	 * @param name the display name
	 */
	public void setDisplayName(@NotNull String name) {
		setPayloadValue(MessageGlobals.DISPLAY_NAME_KEY, name);
	}


	/**
	 * @return the Base64 (string) public key of the sender
	 */
	@Nullable
	public String getPublicKey() {
		return getPayloadValue(MessageGlobals.PUBLIC_KEY_KEY);
	}


	/**
	 * Sets the Base64-encoded public key of the sender.
	 *
	 * @param publicKey the public key
	 */
	public void setPublicKey(@NotNull String publicKey) {
		setPayloadValue(MessageGlobals.PUBLIC_KEY_KEY, publicKey);
	}
}