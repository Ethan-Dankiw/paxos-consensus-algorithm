package net.ethandankiw.data.messages.generic;

import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.utils.TimeUtils;
import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.globals.MessageGlobals;

/**
 * Base class for all PAXOS-related messages (Prepare, Promise, Accept, Accepted, Nack).
 * <p>
 * Implements common getters and setters for proposal number and proposed/accepted leader UUIDs.
 */
public abstract class GenericPaxosMessage extends GenericMessage {

	public static final Logger logger = LoggerFactory.getLogger(GenericPaxosMessage.class);


	/**
	 * Constructs a GenericPaxosMessage with the given type and sender UUID.
	 *
	 * @param type the type of message (must be a PAXOS type).
	 * @param sender the UUID of the message sender.
	 */
	protected GenericPaxosMessage(@NotNull MessageType type, @NotNull UUID sender, @NotNull UUID receiver) {
		super(type, sender, receiver);
	}


	/**
	 * Set the proposal number to be the current UNIX timestamp in millis
	 */
	public void setProposalNumber() {
		long proposalNumber = TimeUtils.now();
		setProposalNumber(proposalNumber);
	}


	/**
	 * Set the proposal number to a defined value
	 */
	public void setProposalNumber(long proposalNumber) {
		setPayloadValue(MessageGlobals.PAXOS_PROPOSAL_NUMBER, String.valueOf(proposalNumber));
	}


	/**
	 * Get the proposal number.
	 *
	 * @return the proposal number as a String, or null if missing
	 */
	public @Nullable String getRawProposalNumber() {
		return getPayloadValue(MessageGlobals.PAXOS_PROPOSAL_NUMBER);
	}


	/**
	 * Set the proposed leader UUID
	 *
	 * @param uuid the proposed leader UUID
	 */
	public void setProposedLeader(@NotNull UUID uuid) {
		setPayloadValue(MessageGlobals.PAXOS_PROPOSED_LEADER, uuid.toString());
	}


	/**
	 * Get the proposed leader UUID.
	 *
	 * @return the proposed leader UUID string, or null if missing
	 */
	public @Nullable String getRawProposedLeader() {
		return getPayloadValue(MessageGlobals.PAXOS_PROPOSED_LEADER);
	}
}