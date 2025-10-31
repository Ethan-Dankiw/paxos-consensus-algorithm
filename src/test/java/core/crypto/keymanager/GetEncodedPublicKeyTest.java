package core.crypto.keymanager;

import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.security.PublicKey;
import java.util.Base64;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import net.ethandankiw.core.crypto.KeyManager;

class GetEncodedPublicKeyTest {

	// Resets the KeyManager before each test to ensure isolation.
	@BeforeEach
	void setUp() throws Exception {
		// Use reflection to reset the publicKey field in KeyManager
		Field publicKeyField = KeyManager.class.getDeclaredField("publicKey");
		publicKeyField.setAccessible(true);
		publicKeyField.set(null, null);

		// Use reflection to reset the privateKey field in KeyManager
		Field privateKeyField = KeyManager.class.getDeclaredField("privateKey");
		privateKeyField.setAccessible(true);
		privateKeyField.set(null, null);
	}


	// Tests that a null is returned when public key has not been generated.
	@Test
	void testGetEncodedPublicKeyWhenNotGenerated() {
		// Tries to get the encoded public key without generating keys first.
		String encodedKey = KeyManager.getEncodedPublicKey();
		// Asserts that the result is null.
		Assertions.assertNull(encodedKey, "Should return null when keys have not been generated.");
	}


	// Tests that a valid Base64 encoded public key is returned.
	@Test
	void testGetEncodedPublicKeySuccessful() {
		// Generates the public and private keys.
		Assertions.assertTrue(KeyManager.generateKeys(), "Key generation should be successful.");
		// Retrieves the encoded public key.
		String encodedKey = KeyManager.getEncodedPublicKey();
		// Asserts that the publicKey is not null.
		Assertions.assertNotNull(encodedKey, "Encoded public key should not be null after generation.");
		// Asserts that the publicKey is not an empty string.
		Assertions.assertFalse(encodedKey.isEmpty(), "Encoded public key should not be empty.");
	}


	// This test covers the missed branch where publicKey encoding returns null.
	@Test
	void testGetEncodedPublicKeyWithEncodingFailure() {
		// We use Mockito to create a mock PublicKey object.
		PublicKey mockPublicKey = Mockito.mock(PublicKey.class, Mockito.withSettings()
																	   .defaultAnswer(Mockito.CALLS_REAL_METHODS));

		// We tell the mock object to return null when getEncoded() is called.
		when(mockPublicKey.getEncoded()).thenReturn(null);

		// We use reflection to temporarily replace the real public key with our mock.
		try {
			java.lang.reflect.Field field = KeyManager.class.getDeclaredField("publicKey");
			field.setAccessible(true);
			field.set(null, mockPublicKey);
		} catch (Exception e) {
			Assertions.fail("Failed to set mock public key");
		}

		// Now, when we call getEncodedPublicKey, it should fail and return null.
		String encodedKey = KeyManager.getEncodedPublicKey();
		Assertions.assertNull(encodedKey, "Should be null when encoding fails");
	}


	@Test
	void testGetEncodedPublicKeyWithBase64EncodingFailure() {
		KeyManager.generateKeys();
		try (MockedStatic<Base64> mockedBase64 = Mockito.mockStatic(Base64.class)) {
			Base64.Encoder mockEncoder = Mockito.mock(Base64.Encoder.class);
			mockedBase64.when(Base64::getEncoder).thenReturn(mockEncoder);
			when(mockEncoder.encodeToString(Mockito.any())).thenReturn(null);

			String encodedKey = KeyManager.getEncodedPublicKey();
			Assertions.assertNull(encodedKey, "Should be null when Base64 encoding fails.");
		}
	}
}