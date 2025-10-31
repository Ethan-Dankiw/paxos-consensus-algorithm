package core.message.serializer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.ethandankiw.core.messaging.MessageSerializer;
import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.messages.handshake.PublicKeyMessage;

class SerializeTest {

	// Tests that a PublicKeyMessage can be successfully serialized into a JSON string.
	@Test
	void testSerialize() {
		UUID uuid = UUID.randomUUID();
		PublicKeyMessage message = new PublicKeyMessage(MessageType.CLIENT_HELLO, uuid);
		message.setDisplayName("test");
		message.setPublicKey("publicKey");
		message.setSignature("sig");
		message.setTimestamp(12345L);

		String expected = String.format("{\"type\":\"CLIENT_HELLO\",\"sender\":\"%s\","
				+ "\"payload\":{\"display_name\":\"test\", \"public_key\":\"publicKey\"},"
				+ "\"signature\":\"sig\",\"timestamp\":12345}", uuid);
		String actual = MessageSerializer.serialize(message);

		assertEquals(expected, actual);
	}
}