package net.ethandankiw.data.globals;

@SuppressWarnings("ClassWithoutLogger")
public class MessageGlobals {

	// Allowed clock skew when verifying the message payload
	public static final Integer MESSAGE_ALLOWED_CLOCK_SKEW = 1000; // ms

	// JSON message keys for GenericMessage
	public static final String MESSAGE_TYPE_KEY = "type";
	public static final String MESSAGE_SENDER_KEY = "sender";
	public static final String MESSAGE_PAYLOAD_KEY = "payload";
	public static final String MESSAGE_SIGNATURE_KEY = "signature";
	public static final String MESSAGE_TIMESTAMP_KEY = "timestamp";

	// JSON message keys for the PublicKeyMessage payload
	public static final String MESSAGE_DISPLAY_NAME_KEY = "display_name";
	public static final String MESSAGE_PUBLIC_KEY_KEY = "public_key";

	// JSON message keys for the NetworkConfigMessage payload
	public static final String MESSAGE_RECEIVER_UUID_KEY = "receiver";
	public static final String MESSAGE_CONFIG_KEY = "config";


	// Private constructor to prevent it being initialized
	private MessageGlobals() {
	}
}
