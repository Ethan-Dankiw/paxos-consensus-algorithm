package core.crypto.keymanager;

import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.util.Base64;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import net.ethandankiw.core.crypto.KeyManager;

class ConvertToPublicKeyTest {

	// Tests converting an invalid Base64 string to a public key.
	@Test
	void testConvertToPublicKeyWithInvalidString() {
		// An invalid Base64 string.
		String invalidKeyString = "not-a-valid-publicKey";
		// Attempts to convert the string.
		PublicKey key = KeyManager.parsePublicKeyString(invalidKeyString);
		// Asserts that the conversion fails and returns null.
		Assertions.assertNull(key, "Conversion should fail for an invalid publicKey string.");
	}


	// Tests a successful conversion from a string to a public key.
	@Test
	void testConvertToPublicKeySuccessfully() {
		// Generates keys.
		KeyManager.generateKeys();
		// Gets the encoded public key.
		String keyString = KeyManager.getEncodedPublicKey();
		// Converts the string to a public key.
		PublicKey key = KeyManager.parsePublicKeyString(keyString);
		// Asserts that the resulting publicKey is not null.
		Assertions.assertNotNull(key, "The converted public key should not be null.");
	}


	@Test
	void testConvertToPublicKeyWithInvalidSpec() {
		// A valid Base64 string, but not a valid publicKey
		String invalidKeySpec = Base64.getEncoder().encodeToString("not a publicKey".getBytes());
		PublicKey key = KeyManager.parsePublicKeyString(invalidKeySpec);
		Assertions.assertNull(key, "Should be null for an invalid publicKey specification.");
	}


	@Test
	void testConvertToPublicKeyWithNoSuchAlgorithmException() {
		KeyManager.generateKeys();
		String keyString = KeyManager.getEncodedPublicKey();
		try (MockedStatic<KeyFactory> mockedKeyFactory = Mockito.mockStatic(KeyFactory.class)) {
			mockedKeyFactory.when(() -> KeyFactory.getInstance(Mockito.anyString()))
							.thenThrow(new NoSuchAlgorithmException("No such algorithm"));
			PublicKey key = KeyManager.parsePublicKeyString(keyString);
			Assertions.assertNull(key);
		}
	}
}