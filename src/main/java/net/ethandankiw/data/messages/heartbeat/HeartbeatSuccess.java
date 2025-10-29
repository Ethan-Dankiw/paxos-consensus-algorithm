package net.ethandankiw.data.messages.heartbeat;

import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.messages.generic.GenericMessage;

public class HeartbeatSuccess extends GenericMessage {

	public static final Logger logger = LoggerFactory.getLogger(HeartbeatSuccess.class);


	/**
	 * Constructs a heartbeat success in response to a heartbeat request
	 *
	 * @param sender the UUID of the message sender.
	 */
	public HeartbeatSuccess(@NotNull UUID sender, @NotNull UUID receiver) {
		super(MessageType.HEARTBEAT_SUCCESS, sender, receiver);
	}
}