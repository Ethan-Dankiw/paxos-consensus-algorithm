package core.message.verifier;

import net.ethandankiw.core.crypto.KeyManager;
import net.ethandankiw.core.messaging.MessageVerifier;
import net.ethandankiw.data.globals.MessageGlobals;
import net.ethandankiw.data.messages.PublicKeyMessage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.Instant;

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
		Mockito.when(message.getPayloadValue(MessageGlobals.MESSAGE_PUBLIC_KEY_KEY)).thenReturn(KeyManager.getEncodedPublicKey());
		Mockito.when(message.getPayload()).thenReturn(java.util.Map.of("key", "value"));
		Mockito.when(message.getSignature()).thenReturn(KeyManager.sign(
				net.ethandankiw.core.messaging.MessageSerializer.serializePayload(java.util.Map.of("key", "value"))));
		Mockito.when(message.getTimestamp()).thenReturn(Instant.now().getEpochSecond());

		boolean result = MessageVerifier.verify(message);
		Assertions.assertTrue(result);
	}

	// Tests that verification fails when the public key is missing from the payload.
	@Test
	void testVerifyPublicKeyMessageMissingKey() {
		PublicKeyMessage message = Mockito.mock(PublicKeyMessage.class);
		Mockito.when(message.getPayloadValue(MessageGlobals.MESSAGE_PUBLIC_KEY_KEY)).thenReturn(null);

		boolean result = MessageVerifier.verify(message);
		Assertions.assertFalse(result);
	}
}