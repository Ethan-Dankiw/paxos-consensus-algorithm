package core.message.verifier;

import java.time.Instant;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import net.ethandankiw.core.crypto.KeyManager;
import net.ethandankiw.core.messaging.MessageVerifier;
import net.ethandankiw.data.globals.MessageGlobals;
import net.ethandankiw.data.messages.handshake.PublicKeyMessage;

class VerifyPublicKeyMessageTest {

	// Generate cryptographic keys once for all tests in this class.
	@BeforeAll
	static void setup() {
		KeyManager.generateKeys();
	}


	// Tests that a valid PublicKeyMessage can be successfully verified.
	@Test
	void testVerifyPublicKeyMessage() {
		PublicKeyMessage message = Mockito.mock(PublicKeyMessage.class);
		Mockito.when(message.getPayloadValue(MessageGlobals.PUBLIC_KEY_KEY))
			   .thenReturn(KeyManager.getEncodedPublicKey());
		Mockito.when(message.getPayload()).thenReturn(java.util.Map.of("publicKey", "value"));
		Mockito.when(message.getSignature())
			   .thenReturn(KeyManager.sign(net.ethandankiw.core.messaging.MessageSerializer.serializePayload(java.util.Map.of("publicKey", "value"))));
		Mockito.when(message.getTimestamp()).thenReturn(Instant.now().getEpochSecond());

		// Get the public key from the payload
		String publicKey = message.getPublicKey();
		Assertions.assertNotNull(publicKey);

		boolean result = MessageVerifier.verify(message, publicKey);
		Assertions.assertTrue(result);
	}
}