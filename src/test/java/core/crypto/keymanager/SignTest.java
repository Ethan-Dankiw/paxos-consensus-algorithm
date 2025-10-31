package core.crypto.keymanager;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.SignatureException;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import net.ethandankiw.core.crypto.KeyManager;
import net.ethandankiw.core.utils.Base64Utils;

class SignTest {

	// Resets the KeyManager before each test.
	@BeforeEach
	void setUp() throws Exception {
		Field privateKeyField = KeyManager.class.getDeclaredField("privateKey");
		privateKeyField.setAccessible(true);
		privateKeyField.set(null, null);
	}


	// Tests signing when the private key has not been generated.
	@Test
	void testSignWithNoPrivateKey() {
		// Data to be signed.
		String data = "test data";
		// Attempts to sign data without generating keys first.
		String signature = KeyManager.sign(data);
		// Asserts that the result is null.
		Assertions.assertNull(signature, "Signing should fail if the private key doesn't exist.");
	}


	// Tests successful data signing.
	@Test
	void testSignSuccessfully() {
		// Generates keys.
		KeyManager.generateKeys();
		// Data to be signed.
		String data = "test data for signing";
		// Signs the data.
		String signature = KeyManager.sign(data);
		// Asserts that the signature is not null.
		Assertions.assertNotNull(signature, "Signature should not be null for a valid signing operation.");
	}


	// This test simulates a failure in Base64 encoding after signing.
	@Test
	void testSignWithEncodingFailure() {
		// We use Mockito to mock the Base64Utils class.
		try (MockedStatic<Base64Utils> mocked = Mockito.mockStatic(Base64Utils.class, Mockito.withSettings()
																							 .defaultAnswer(Mockito.CALLS_REAL_METHODS))) {
			// We tell the mock to return null for any encoding attempt.
			mocked.when(() -> Base64Utils.encodeToString(Mockito.any())).thenReturn(null);
			KeyManager.generateKeys();
			// The sign method should now return null due to the encoding failure.
			String signature = KeyManager.sign("test data");
			Assertions.assertNull(signature, "Signature should be null if encoding fails.");
		}
	}


	// NEW: Tests the catch block for NoSuchAlgorithmException.
	@Test
	void testSignWithNoSuchAlgorithm() {
		KeyManager.generateKeys();
		// We temporarily replace the real Signature class with a mock.
		try (var mockedSignature = Mockito.mockStatic(Signature.class)) {
			// When getInstance is called, we force it to throw the exception.
			mockedSignature.when(() -> Signature.getInstance(Mockito.anyString()))
						   .thenThrow(new NoSuchAlgorithmException("Algorithm not available"));

			// Call the sign method and assert it returns null as per the catch block.
			String signature = KeyManager.sign("test data");
			Assertions.assertNull(signature, "Signature should be null when the algorithm doesn't exist.");
		}
	}


	// NEW: Tests the catch block for InvalidKeyException.
	@Test
	void testSignWithInvalidKey() throws InvalidKeyException {
		KeyManager.generateKeys();
		// Create a mock Signature instance.
		Signature mockSigner = mock(Signature.class);
		// Tell the mock to throw an InvalidKeyException when initSign is called.
		Mockito.doThrow(new InvalidKeyException()).when(mockSigner).initSign(Mockito.any(PrivateKey.class));

		// Mock the static getInstance method to return our mock signer.
		try (var mockedSignature = Mockito.mockStatic(Signature.class)) {
			mockedSignature.when(() -> Signature.getInstance(Mockito.anyString())).thenReturn(mockSigner);

			// Now, calling sign should trigger our exception.
			String signature = KeyManager.sign("test data");
			Assertions.assertNull(signature, "Signature should be null for an invalid publicKey.");
		}
	}


	// NEW: Tests the catch block for SignatureException.
	@Test
	void testSignWithSignatureException() throws SignatureException {
		KeyManager.generateKeys();
		// Create a mock Signature instance.
		Signature mockSigner = mock(Signature.class);
		// Tell the mock to throw a SignatureException when sign() is called.
		when(mockSigner.sign()).thenThrow(new SignatureException("Signature failed"));

		// Mock the static getInstance method to return our mock signer.
		try (var mockedSignature = Mockito.mockStatic(Signature.class)) {
			mockedSignature.when(() -> Signature.getInstance(Mockito.anyString())).thenReturn(mockSigner);

			// Calling sign should now trigger the SignatureException.
			String signature = KeyManager.sign("test data");
			Assertions.assertNull(signature, "Signature should be null if signing fails.");
		}
	}

}