package core.message.factory;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import net.ethandankiw.core.messaging.MessageFactory;
import net.ethandankiw.data.messages.generic.GenericMessage;
import net.ethandankiw.data.messages.handshake.PublicKeyMessage;

class FromJsonTest {

	// Tests that a valid JSON string can be successfully parsed into a PublicKeyMessage.
	@Test
	void testFromJsonValid() {
		String json = "{\"type\":\"CLIENT_HELLO\",\"sender\":\"00000000-0000-0000-0000-000000000000\","
				+ "\"payload\":{\"display_name\":\"test\",\"public_key\":\"testKey\"},"
				+ "\"signature\":\"testSig\",\"timestamp\":12345}";
		GenericMessage result = MessageFactory.fromJson(json);
		Assertions.assertInstanceOf(PublicKeyMessage.class, result);
	}


	// Tests that a server hello message can be successfully parsed.
	@Test
	void testServerHelloFromJsonValid() {
		String json = "{\"type\":\"SERVER_HELLO\",\"sender\":\"00000000-0000-0000-0000-000000000000\","
				+ "\"payload\":{\"display_name\":\"test\",\"public_key\":\"testKey\"},"
				+ "\"signature\":\"testSig\",\"timestamp\":12345}";
		GenericMessage result = MessageFactory.fromJson(json);
		Assertions.assertInstanceOf(PublicKeyMessage.class, result);
	}


	// Tests that an invalid JSON string returns null.
	@Test
	void testFromJsonInvalidJson() {
		String json = "not a valid json string";
		GenericMessage result = MessageFactory.fromJson(json);
		Assertions.assertNull(result);
	}


	// Tests that a JSON string with a missing 'type' field returns null.
	@Test
	void testFromJsonMissingType() {
		String json = "{\"sender\":\"00000000-0000-0000-0000-000000000000\","
				+ "\"payload\":{\"display_name\":\"test\",\"public_key\":\"testKey\"},"
				+ "\"signature\":\"testSig\",\"timestamp\":12345}";
		GenericMessage result = MessageFactory.fromJson(json);
		Assertions.assertNull(result);
	}


	// Tests that a JSON string with a missing 'sender' field returns null.
	@Test
	void testFromJsonMissingSender() {
		String json =
				"{\"type\":\"CLIENT_HELLO\"," + "\"payload\":{\"display_name\":\"test\",\"public_key\":\"testKey\"},"
						+ "\"signature\":\"testSig\",\"timestamp\":12345}";
		GenericMessage result = MessageFactory.fromJson(json);
		Assertions.assertNull(result);
	}


	// Tests that a JSON string with a missing 'timestamp' field returns null.
	@Test
	void testFromJsonMissingTimestamp() {
		String json = "{\"type\":\"CLIENT_HELLO\",\"sender\":\"00000000-0000-0000-0000-000000000000\","
				+ "\"payload\":{\"display_name\":\"test\",\"public_key\":\"testKey\"}," + "\"signature\":\"testSig\"}";
		GenericMessage result = MessageFactory.fromJson(json);
		Assertions.assertNull(result);
	}


	// Tests that a JSON string with a missing 'signature' field returns null.
	@Test
	void testFromJsonMissingSignature() {
		String json = "{\"type\":\"CLIENT_HELLO\",\"sender\":\"00000000-0000-0000-0000-000000000000\","
				+ "\"payload\":{\"display_name\":\"test\",\"public_key\":\"testKey\"}," + "\"timestamp\":12345}";
		GenericMessage result = MessageFactory.fromJson(json);
		Assertions.assertNull(result);
	}


	// Tests that a JSON string with a missing 'payload' field returns null.
	@Test
	void testFromJsonMissingPayload() {
		String json = "{\"type\":\"CLIENT_HELLO\",\"sender\":\"00000000-0000-0000-0000-000000000000\","
				+ "\"signature\":\"testSig\",\"timestamp\":12345}";
		GenericMessage result = MessageFactory.fromJson(json);
		Assertions.assertNull(result);
	}


	// Tests that a JSON string with an invalid UUID for the sender returns null.
	@Test
	void testFromJsonInvalidSender() {
		String json = "{\"type\":\"CLIENT_HELLO\",\"sender\":\"not-a-uuid\","
				+ "\"payload\":{\"display_name\":\"test\",\"public_key\":\"testKey\"},"
				+ "\"signature\":\"testSig\",\"timestamp\":12345}";
		GenericMessage result = MessageFactory.fromJson(json);
		Assertions.assertNull(result);
	}


	// Tests that a JSON string with an invalid message type returns null.
	@Test
	void testFromJsonInvalidType() {
		String json = "{\"type\":\"INVALID_TYPE\",\"sender\":\"00000000-0000-0000-0000-000000000000\","
				+ "\"payload\":{\"display_name\":\"test\",\"public_key\":\"testKey\"},"
				+ "\"signature\":\"testSig\",\"timestamp\":12345}";
		GenericMessage result = MessageFactory.fromJson(json);
		Assertions.assertNull(result);
	}


	// Tests that a JSON string with an unknown message type returns null.
	@Test
	void testFromJsonUnknownType() {
		String json = "{\"type\":\"UNKNOWN\",\"sender\":\"00000000-0000-0000-0000-000000000000\","
				+ "\"payload\":{\"display_name\":\"test\",\"public_key\":\"testKey\"},"
				+ "\"signature\":\"testSig\",\"timestamp\":12345}";
		GenericMessage result = MessageFactory.fromJson(json);
		Assertions.assertNull(result);
	}
}