package net.ethandankiw.data.messages.paxos;

import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.messages.generic.GenericPaxosMessage;

/**
 * Message sent by a Proposer to an Acceptor requesting the acceptance of a specific value (proposed leader) under a
 * specific proposal number.
 */
public class PaxosAcceptMessage extends GenericPaxosMessage {

	public static final Logger logger = LoggerFactory.getLogger(PaxosAcceptMessage.class);


	/**
	 * Constructs a PaxosAcceptMessage. Proposal number and proposed leader must be set via setters.
	 *
	 * @param sender the UUID of the message sender.
	 */
	public PaxosAcceptMessage(@NotNull UUID sender, @NotNull UUID receiver) {
		super(MessageType.PAXOS_ACCEPT, sender, receiver);
	}
}