package net.ethandankiw.data.messages.paxos;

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
//		payload: {
//			client: client uuid of the elected user
//		},
//		timestamp: UNIX timestamp of payload signature
//		signature: base64 encoded payload signature
// }

public class PaxosElectMessage extends GenericMessage {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(PaxosElectMessage.class);


	/**
	 * Constructs a PaxosElectMessage with the given type and sender UUID
	 *
	 * @param sender the UUID of the message sender
	 */
	public PaxosElectMessage(@NotNull UUID sender, @NotNull UUID receiver) {
		// Populate the generic message super class
		super(MessageType.PAXOS_ELECT_CLIENT, sender, receiver);
	}


	/**
	 * Set the client uuid for the config change
	 * <p></p>
	 * INPUT PARAM SHOULD BE ENCRYPTED
	 */
	public void setClientUuid(@NotNull String uuid) {
		setPayloadValue(MessageGlobals.PAXOS_ELECT_CLIENT_UUID, uuid);
	}


	/**
	 * Get the stringifed Node UUID for which this config change is intended to
	 *
	 * @return the stringified UUID of the intended receiver, or null if not set
	 */
	public @Nullable String getRawClientUuid() {
		return getPayloadValue(MessageGlobals.PAXOS_ELECT_CLIENT_UUID);
	}
}