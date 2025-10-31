package data.messages.generic;

import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.messages.generic.GenericMessage;

class StorePayloadInfoTest {

	// Tests that payload information is stored correctly.
	@Test
	void testStorePayloadInfo() {
		TestMessage message = new TestMessage(MessageType.CLIENT_HELLO, UUID.randomUUID());
		Map<String, String> payload = Map.of("key1", "value1", "key2", "value2");
		String signature = "test-signature";
		Long timestamp = 1234567890L;

		message.storePayloadInfo(payload, signature, timestamp);

		Assertions.assertEquals(payload, message.getPayload());
		Assertions.assertEquals(signature, message.getSignature());
		Assertions.assertEquals(timestamp, message.getTimestamp());
	}

	// An abstract class to test GenericMessage's functionality.
	private static class TestMessage extends GenericMessage {

		protected TestMessage(MessageType type, UUID sender) {
			super(type, sender);
		}
	}
}