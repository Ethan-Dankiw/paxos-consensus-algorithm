package net.ethandankiw.data.messages.paxos;

import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.messages.generic.GenericPaxosMessage;

/**
 * Message to indicate that no response is needed
 */
public class PaxosNoMessage extends GenericPaxosMessage {

	public static final Logger logger = LoggerFactory.getLogger(PaxosNoMessage.class);


	/**
	 * Constructs a PaxosAcceptedMessage. Proposal number and accepted leader must be set via setters.
	 *
	 * @param sender the UUID of the message sender.
	 */
	public PaxosNoMessage(@NotNull UUID sender, @NotNull UUID receiver) {
		super(MessageType.PAXOS_NO_RESPONSE, sender, receiver);
	}
}