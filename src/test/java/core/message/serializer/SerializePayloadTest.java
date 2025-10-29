package core.message.serializer;

import net.ethandankiw.core.messaging.MessageSerializer;
import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.messages.handshake.PublicKeyMessage;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SerializePayloadTest {
	// Tests that a message with an empty payload can be successfully serialized.
	@Test
	void testSerializeEmptyPayload() {
		UUID uuid = UUID.randomUUID();
		PublicKeyMessage message = new PublicKeyMessage(MessageType.CLIENT_HELLO, uuid);
		message.setSignature("sig");
		message.setTimestamp(12345L);

		String expected = String.format("{\"type\":\"CLIENT_HELLO\",\"sender\":\"%s\"," +
				"\"payload\":{},\"signature\":\"sig\",\"timestamp\":12345}", uuid);
		String actual = MessageSerializer.serialize(message);

		assertEquals(expected, actual);
	}
}