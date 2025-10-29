package net.ethandankiw.data.messages.paxos;

import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.messages.generic.GenericPaxosMessage;

/**
 * Message sent by a Learner or Proposer to announce the final consensus leader to the network.
 */
public class PaxosAnnounceMessage extends GenericPaxosMessage {

	public static final Logger logger = LoggerFactory.getLogger(PaxosAnnounceMessage.class);


	/**
	 * Constructs a PaxosAnnounceMessage. Elected leader must be set via setter.
	 *
	 * @param sender the UUID of the message sender.
	 */
	public PaxosAnnounceMessage(@NotNull UUID sender, @NotNull UUID receiver) {
		super(MessageType.PAXOS_ANNOUNCE, sender, receiver);
	}
}