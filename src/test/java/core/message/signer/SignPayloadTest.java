package core.message.signer;

import static org.mockito.ArgumentMatchers.any;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import net.ethandankiw.core.crypto.KeyManager;
import net.ethandankiw.core.messaging.MessageSecurity;
import net.ethandankiw.data.messages.generic.GenericMessage;
import net.ethandankiw.data.records.message.MessageSignature;

class SignPayloadTest {

	// Generate cryptographic keys once for all tests in this class.
	@BeforeAll
	static void setup() {
		KeyManager.generateKeys();
	}


	// Tests that a message payload can be successfully signed.
	@Test
	void testSignPayload() {
		GenericMessage message = Mockito.mock(GenericMessage.class);
		Mockito.when(message.getPayload()).thenReturn(java.util.Map.of("publicKey", "value"));

		MessageSignature signature = MessageSecurity.signPayload(message);
		Assertions.assertNotNull(signature);
	}


	// Tests that signing fails when the KeyManager fails to sign the data.
	@Test
	void testSignPayloadKeyManagerFailure() {
		try (MockedStatic<KeyManager> mocked = Mockito.mockStatic(KeyManager.class)) {
			mocked.when(() -> KeyManager.sign(any(String.class))).thenReturn(null);

			GenericMessage message = Mockito.mock(GenericMessage.class);
			Mockito.when(message.getPayload()).thenReturn(java.util.Map.of("publicKey", "value"));
			MessageSignature signature = MessageSecurity.signPayload(message);
			Assertions.assertNull(signature);
		}
	}
}