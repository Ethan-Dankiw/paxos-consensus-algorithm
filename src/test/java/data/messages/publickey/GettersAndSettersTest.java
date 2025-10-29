package data.messages.publickey;

import net.ethandankiw.data.enums.MessageType;
import net.ethandankiw.data.messages.handshake.PublicKeyMessage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

class GettersAndSettersTest {

	private PublicKeyMessage message;

	// Initialize a new PublicKeyMessage before each test.
	@BeforeEach
	void setup() {
		message = new PublicKeyMessage(MessageType.SERVER_HELLO, UUID.randomUUID());
	}

	// Tests the setDisplayName and getDisplayName methods.
	@Test
	void testSetAndGetDisplayName() {
		String name = "TestServer";
		message.setDisplayName(name);
		Assertions.assertEquals(name, message.getDisplayName());
	}

	// Tests the setPublicKey and getPublicKey methods.
	@Test
	void testSetAndGetPublicKey() {
		String publicKey = "test-public-publicKey";
		message.setPublicKey(publicKey);
		Assertions.assertEquals(publicKey, message.getPublicKey());
	}
}