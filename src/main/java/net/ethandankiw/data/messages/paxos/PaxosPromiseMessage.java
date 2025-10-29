package net.ethandankiw.data.messages.paxos;

import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.messages.generic.GenericPaxosMessage;

/**
 * Message sent by an Acceptor to a Proposer in response to a Prepare request, promising not to accept proposals with a
 * number less than the promised number.
 */
public class PaxosPromiseMessage extends GenericPaxosMessage {

	public static final Logger logger = LoggerFactory.getLogger(PaxosPromiseMessage.class);


	/**
	 * Constructs a PaxosPromiseMessage. The promised proposal number must be set via setter.
	 *
	 * @param sender the UUID of the message sender.
	 */
	public PaxosPromiseMessage(@NotNull UUID sender, @NotNull UUID receiver) {
		super(MessageType.PAXOS_PROMISE, sender, receiver);
	}
}