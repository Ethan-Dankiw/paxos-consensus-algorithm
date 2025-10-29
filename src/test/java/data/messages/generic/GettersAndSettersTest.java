package data.messages.generic;

import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.messages.generic.GenericMessage;

import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

class GettersAndSettersTest {

	// An abstract class to test GenericMessage's functionality.
	private static class TestMessage extends GenericMessage {
		public TestMessage(MessageType type, UUID sender) {
			super(type, sender);
		}

		@Override
		public void setPayloadValue(@NotNull String key, @NotNull String value) {
			super.setPayloadValue(key, value);
		}
	}

	private TestMessage message;
	private final UUID sender = UUID.randomUUID();
	private final MessageType type = MessageType.CLIENT_HELLO;

	// Initialize a new TestMessage before each test.
	@BeforeEach
	void setup() {
		message = new TestMessage(type, sender);
	}

	// Tests the getType method.
	@Test
	void testGetType() {
		Assertions.assertEquals(type, message.getType());
	}

	// Tests the getSender method.
	@Test
	void testGetSender() {
		Assertions.assertEquals(sender, message.getSender());
	}

	// Tests the setTimestamp and getTimestamp methods.
	@Test
	void testSetAndGetTimestamp() {
		Long timestamp = 12345L;
		message.setTimestamp(timestamp);
		Assertions.assertEquals(timestamp, message.getTimestamp());
	}

	// Tests the setSignature and getSignature methods.
	@Test
	void testSetAndGetSignature() {
		String signature = "test-signature";
		message.setSignature(signature);
		Assertions.assertEquals(signature, message.getSignature());
	}

	// Tests the setPayloadValue and getPayloadValue methods.
	@Test
	void testSetAndGetPayloadValue() {
		String key = "testKey";
		String value = "testValue";
		message.setPayloadValue(key, value);
		Assertions.assertEquals(value, message.getPayloadValue(key));
	}

	// Tests getting a value for a non-existent publicKey from the payload.
	@Test
	void testGetPayloadValueMissing() {
		Assertions.assertNull(message.getPayloadValue("nonExistentKey"));
	}
}