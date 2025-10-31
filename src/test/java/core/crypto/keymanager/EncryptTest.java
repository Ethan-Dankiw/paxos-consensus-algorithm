package core.crypto.keymanager;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import net.ethandankiw.core.crypto.KeyManager;
import net.ethandankiw.core.utils.Base64Utils;

class EncryptTest {

	// Generates keys before each test.
	@BeforeEach
	void setUp() {
		KeyManager.generateKeys();
	}


	// Tests encryption with an invalid public key.
	@Test
	void testEncryptWithInvalidKey() {
		// Defines an invalid publicKey string.
		String invalidKey = "invalid-publicKey";
		// Data to encrypt.
		String data = "some data";
		// Tries to encrypt with the invalid publicKey.
		String encryptedData = KeyManager.encrypt(invalidKey, data);
		// Asserts that the encryption fails and returns null.
		Assertions.assertNull(encryptedData, "Encryption should fail with an invalid public key.");
	}


	// Tests successful encryption.
	@Test
	void testEncryptSuccessfully() {
		// Gets the encoded public key.
		String publicKey = KeyManager.getEncodedPublicKey();
		Assertions.assertNotNull(publicKey, "Public publicKey should exist");
		// Data to encrypt.
		String data = "some secret data";
		// Encrypts the data.
		String encryptedData = KeyManager.encrypt(publicKey, data);
		// Asserts that the encrypted data is not null.
		Assertions.assertNotNull(encryptedData, "Encrypted data should not be null.");
	}


	// This test covers the missed branch where encoding of encrypted data fails.
	@Test
	void testEncryptWithEncodingFailure() {
		// Gets the encoded public key.
		String publicKey = KeyManager.getEncodedPublicKey();
		Assertions.assertNotNull(publicKey, "Public publicKey should exist");

		// We mock the Base64Utils to simulate an encoding failure.
		try (MockedStatic<Base64Utils> mocked = Mockito.mockStatic(Base64Utils.class, Mockito.withSettings()
																							 .defaultAnswer(Mockito.CALLS_REAL_METHODS))) {
			// Any attempt to encode will return null.
			mocked.when(() -> Base64Utils.encodeToString(any())).thenReturn(null);

			// The encrypt method should now return null.
			String encrypted = KeyManager.encrypt(publicKey, "test data");
			Assertions.assertNull(encrypted, "Encryption should be null if encoding fails.");
		}
	}


	@Test
	void testEncryptWithBadPadding() throws IllegalBlockSizeException, BadPaddingException, InvalidKeyException {
		String publicKey = KeyManager.getEncodedPublicKey();
		Assertions.assertNotNull(publicKey, "Public publicKey should exist");
		// Mock the Cipher class to throw BadPaddingException
		try (MockedStatic<Cipher> mocked = Mockito.mockStatic(Cipher.class, Mockito.withSettings()
																				   .defaultAnswer(Mockito.CALLS_REAL_METHODS))) {
			Cipher mockCipher = mock(Cipher.class, Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
			Mockito.doThrow(new BadPaddingException()).when(mockCipher).doFinal(any());
			mocked.when(() -> Cipher.getInstance(anyString())).thenReturn(mockCipher);
			// This requires setting up the mock to be initialized correctly before doFinal is called.
			Mockito.doNothing().when(mockCipher).init(Mockito.anyInt(), any(PublicKey.class));

			String encrypted = KeyManager.encrypt(publicKey, "test data");
			Assertions.assertNull(encrypted, "Encryption should fail with bad padding.");
		}
	}


	@Test
	void testEncryptWithInvalidKeyException() throws InvalidKeyException {
		String publicKey = KeyManager.getEncodedPublicKey();
		Assertions.assertNotNull(publicKey, "Public publicKey should exist");
		Cipher mockCipher = mock(Cipher.class);

		// FIX: Replaced the raw value Cipher.ENCRYPT_MODE with the eq() matcher.
		Mockito.doThrow(new InvalidKeyException()).when(mockCipher).init(eq(Cipher.ENCRYPT_MODE), any(PublicKey.class));

		try (var mockedCipher = Mockito.mockStatic(Cipher.class)) {
			mockedCipher.when(() -> Cipher.getInstance(anyString())).thenReturn(mockCipher);
			String encrypted = KeyManager.encrypt(publicKey, "test data");
			Assertions.assertNull(encrypted);
		}
	}


	@Test
	void testEncryptWithBadPaddingException() throws Exception {
		String publicKey = KeyManager.getEncodedPublicKey();
		Assertions.assertNotNull(publicKey, "Public publicKey should exist");
		Cipher mockCipher = mock(Cipher.class);
		when(mockCipher.doFinal(any())).thenThrow(new BadPaddingException());

		try (var mockedCipher = Mockito.mockStatic(Cipher.class)) {
			mockedCipher.when(() -> Cipher.getInstance(anyString())).thenReturn(mockCipher);
			String encrypted = KeyManager.encrypt(publicKey, "test data");
			Assertions.assertNull(encrypted);
		}
	}


	@Test
	void testEncryptWithIllegalBlockSizeException() throws Exception {
		String publicKey = KeyManager.getEncodedPublicKey();
		Assertions.assertNotNull(publicKey, "Public publicKey should exist");
		Cipher mockCipher = mock(Cipher.class);
		when(mockCipher.doFinal(any())).thenThrow(new IllegalBlockSizeException());

		try (var mockedCipher = Mockito.mockStatic(Cipher.class)) {
			mockedCipher.when(() -> Cipher.getInstance(anyString())).thenReturn(mockCipher);
			String encrypted = KeyManager.encrypt(publicKey, "test data");
			Assertions.assertNull(encrypted);
		}
	}


	@Test
	void testEncryptWithNoSuchPaddingException() throws NoSuchPaddingException, NoSuchAlgorithmException {
		String publicKey = KeyManager.getEncodedPublicKey();
		Assertions.assertNotNull(publicKey, "Public publicKey should exist");
		try (var mockedCipher = Mockito.mockStatic(Cipher.class)) {
			mockedCipher.when(() -> Cipher.getInstance(anyString()))
						.thenThrow(new NoSuchPaddingException("No such padding"));
			String encrypted = KeyManager.encrypt(publicKey, "test data");
			Assertions.assertNull(encrypted);
		}
	}


	@Test
	void testEncryptWithNoSuchAlgorithmException() throws NoSuchPaddingException, NoSuchAlgorithmException {
		String publicKey = KeyManager.getEncodedPublicKey();
		Assertions.assertNotNull(publicKey, "Public publicKey should exist");
		try (var mockedCipher = Mockito.mockStatic(Cipher.class)) {
			mockedCipher.when(() -> Cipher.getInstance(anyString()))
						.thenThrow(new NoSuchAlgorithmException("No such algorithm"));
			String encrypted = KeyManager.encrypt(publicKey, "test data");
			Assertions.assertNull(encrypted);
		}
	}
}