package core.message.verifier;

import java.time.Instant;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import net.ethandankiw.core.crypto.KeyManager;
import net.ethandankiw.core.messaging.MessageVerifier;
import net.ethandankiw.data.messages.generic.GenericMessage;

class VerifyGenericMessageTest {

	// Generate cryptographic keys once for all tests in this class.
	@BeforeAll
	static void setup() {
		KeyManager.generateKeys();
	}


	// Tests that a valid GenericMessage can be successfully verified.
	@Test
	void testVerifyGenericMessage() {
		GenericMessage message = Mockito.mock(GenericMessage.class);
		Mockito.when(message.getPayload()).thenReturn(java.util.Map.of("publicKey", "value"));
		Mockito.when(message.getSignature())
			   .thenReturn(KeyManager.sign(net.ethandankiw.core.messaging.MessageSerializer.serializePayload(java.util.Map.of("publicKey", "value"))));
		Mockito.when(message.getTimestamp()).thenReturn(Instant.now().getEpochSecond());

		boolean result = MessageVerifier.verify(message, KeyManager.getEncodedPublicKey());
		Assertions.assertTrue(result);
	}


	// Tests that verification fails when the signature is null.
	@Test
	void testVerifyGenericMessageMissingSignature() {
		GenericMessage message = Mockito.mock(GenericMessage.class);
		Mockito.when(message.getPayload()).thenReturn(java.util.Map.of("publicKey", "value"));
		Mockito.when(message.getSignature()).thenReturn(null);
		Mockito.when(message.getTimestamp()).thenReturn(Instant.now().getEpochSecond());

		boolean result = MessageVerifier.verify(message, KeyManager.getEncodedPublicKey());
		Assertions.assertFalse(result);
	}


	// Tests that verification fails when the timestamp is null.
	@Test
	void testVerifyGenericMessageMissingTimestamp() {
		GenericMessage message = Mockito.mock(GenericMessage.class);
		Mockito.when(message.getPayload()).thenReturn(java.util.Map.of("publicKey", "value"));
		Mockito.when(message.getSignature()).thenReturn("test-signature");
		Mockito.when(message.getTimestamp()).thenReturn(null);

		boolean result = MessageVerifier.verify(message, KeyManager.getEncodedPublicKey());
		Assertions.assertFalse(result);
	}


	// Tests that verification fails when the timestamp is too old.
	@Test
	void testVerifyGenericMessageTimestampTooOld() {
		GenericMessage message = Mockito.mock(GenericMessage.class);
		Mockito.when(message.getPayload()).thenReturn(java.util.Map.of("publicKey", "value"));
		Mockito.when(message.getSignature()).thenReturn("test-signature");
		Mockito.when(message.getTimestamp()).thenReturn(Instant.now().getEpochSecond() - 2000);

		boolean result = MessageVerifier.verify(message, KeyManager.getEncodedPublicKey());
		Assertions.assertFalse(result);
	}


	// Tests that verification fails when the signature is invalid.
	@Test
	void testVerifyGenericMessageInvalidSignature() {
		GenericMessage message = Mockito.mock(GenericMessage.class);
		Mockito.when(message.getPayload()).thenReturn(java.util.Map.of("publicKey", "value"));
		Mockito.when(message.getSignature()).thenReturn("invalid-signature");
		Mockito.when(message.getTimestamp()).thenReturn(Instant.now().getEpochSecond());

		boolean result = MessageVerifier.verify(message, KeyManager.getEncodedPublicKey());
		Assertions.assertFalse(result);
	}
}