package net.ethandankiw.data.messages.paxos;

import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.messages.generic.GenericPaxosMessage;

/**
 * Message sent by an Acceptor to Learners indicating a value has been accepted. Includes the accepted proposal number
 * and the UUID of the accepted leader.
 */
public class PaxosAcceptedMessage extends GenericPaxosMessage {

	public static final Logger logger = LoggerFactory.getLogger(PaxosAcceptedMessage.class);


	/**
	 * Constructs a PaxosAcceptedMessage. Proposal number and accepted leader must be set via setters.
	 *
	 * @param sender the UUID of the message sender.
	 */
	public PaxosAcceptedMessage(@NotNull UUID sender, @NotNull UUID receiver) {
		super(MessageType.PAXOS_ACCEPTED, sender, receiver);
	}
}