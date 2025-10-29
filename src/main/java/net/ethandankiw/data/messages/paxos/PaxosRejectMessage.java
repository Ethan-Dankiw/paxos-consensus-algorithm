package net.ethandankiw.data.messages.paxos;

import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.globals.MessageGlobals;
import net.ethandankiw.data.messages.generic.GenericPaxosMessage;

/**
 * Message sent by an Acceptor to a Proposer indicating the Prepare/Accept message was rejected due to a higher proposal
 * number already being processed.
 */
public class PaxosRejectMessage extends GenericPaxosMessage {

	public static final Logger logger = LoggerFactory.getLogger(PaxosRejectMessage.class);


	/**
	 * Constructs a PaxosNackMessage. The proposal number causing the NACK must be set via setter.
	 *
	 * @param sender the UUID of the message sender.
	 */
	public PaxosRejectMessage(@NotNull UUID sender, @NotNull UUID receiver) {
		super(MessageType.PAXOS_REJECT, sender, receiver);
	}
}