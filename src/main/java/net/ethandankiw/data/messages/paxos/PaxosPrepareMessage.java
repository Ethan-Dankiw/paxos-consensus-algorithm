package net.ethandankiw.data.messages.paxos;

import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.messages.generic.GenericPaxosMessage;

/**
 * Message sent by a Proposer to all Acceptors to initiate a consensus round.
 */
public class PaxosPrepareMessage extends GenericPaxosMessage {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(PaxosPrepareMessage.class);


	/**
	 * Constructs a PaxosPrepareMessage.
	 *
	 * @param sender the UUID of the message sender.
	 */
	public PaxosPrepareMessage(@NotNull UUID sender, @NotNull UUID receiver) {
		super(MessageType.PAXOS_PREPARE, sender, receiver);
	}
}