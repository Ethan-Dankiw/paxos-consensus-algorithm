package net.ethandankiw.data.messages.heartbeat;

import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.messages.generic.GenericMessage;

public class HeartbeatRequest extends GenericMessage {

	public static final Logger logger = LoggerFactory.getLogger(HeartbeatRequest.class);


	/**
	 * Constructs a HeartbeatRequest
	 *
	 * @param sender the UUID of the message sender.
	 */
	public HeartbeatRequest(@NotNull UUID sender, @NotNull UUID receiver) {
		super(MessageType.HEARTBEAT_REQUEST, sender, receiver);
	}
}