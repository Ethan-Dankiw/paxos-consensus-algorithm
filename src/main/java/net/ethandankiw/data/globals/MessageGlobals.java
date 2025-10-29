package net.ethandankiw.data.globals;

@SuppressWarnings("ClassWithoutLogger")
public class MessageGlobals {

	// Allowed clock skew when verifying the message payload
	public static final Integer ALLOWED_CLOCK_SKEW = 1000; // ms

	// JSON message keys for GenericMessage
	public static final String TYPE_KEY = "type";
	public static final String SENDER_KEY = "sender";
	public static final String RECEIVER_KEY = "receiver";
	public static final String PAYLOAD_KEY = "payload";
	public static final String SIGNATURE_KEY = "signature";
	public static final String TIMESTAMP_KEY = "timestamp";

	// JSON message keys for the PublicKeyMessage payload
	public static final String DISPLAY_NAME_KEY = "display_name";
	public static final String PUBLIC_KEY_KEY = "public_key";

	// JSON message keys for the NetworkConfigMessage payload
	public static final String CONFIG_KEY = "config";

	// JSON message keys for the PaxosElectMessage payload
	public static final String PAXOS_ELECT_CLIENT_COMMAND = "ELECT";
	public static final String PAXOS_ELECT_CLIENT_UUID = "client";

	// JSON message keys used in all PAXOS message payloads
	public static final String PAXOS_PROPOSAL_NUMBER = "proposal_number";
	public static final String PAXOS_PROPOSED_LEADER = "proposed_leader";


	// Private constructor to prevent it being initialized
	private MessageGlobals() {
	}
}
