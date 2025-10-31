package core.crypto.keymanager;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.Signature;
import java.security.SignatureException;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import net.ethandankiw.core.crypto.KeyManager;

class VerifyTest {

	private final String data = "some data to verify";
	private String publicKey;
	private String signature;


	// Sets up the public key and a valid signature.
	@BeforeEach
	void setUp() {
		KeyManager.generateKeys();
		publicKey = KeyManager.getEncodedPublicKey();
		signature = KeyManager.sign(data);
	}


	// Tests verification with an invalid signature.
	@Test
	void testVerifyWithInvalidSignature() {
		// An invalid Base64 string.
		String invalidSignature = "not-a-valid-signature";
		// Tries to verify with the invalid signature.
		boolean result = KeyManager.verify(data, invalidSignature, publicKey);
		// Asserts that verification fails.
		Assertions.assertFalse(result, "Verification should fail with an invalid signature.");
	}


	// Tests verification with an invalid public key.
	@Test
	void testVerifyWithInvalidPublicKey() {
		// An invalid public key string.
		String invalidKey = "invalid-public-publicKey";
		// Tries to verify with the invalid publicKey.
		boolean result = KeyManager.verify(data, signature, invalidKey);
		// Asserts that verification fails.
		Assertions.assertFalse(result, "Verification should fail with an invalid public key.");
	}


	// Tests successful verification.
	@Test
	void testVerifySuccessfully() {
		// Verifies the data with a valid signature and public key.
		boolean result = KeyManager.verify(data, signature, publicKey);
		// Asserts that the verification is successful.
		Assertions.assertTrue(result, "Verification should be successful with valid data, signature, and publicKey.");
	}


	@Test
	void testVerifyWithNoSuchAlgorithmException() {
		try (MockedStatic<Signature> mockedSignature = Mockito.mockStatic(Signature.class)) {
			mockedSignature.when(() -> Signature.getInstance(Mockito.anyString()))
						   .thenThrow(new NoSuchAlgorithmException("No such algorithm"));
			boolean result = KeyManager.verify(data, signature, publicKey);
			Assertions.assertFalse(result);
		}
	}


	@Test
	void testVerifyWithInvalidKeyException() throws InvalidKeyException {
		try (MockedStatic<Signature> mockedSignature = Mockito.mockStatic(Signature.class)) {
			Signature mockSigner = Mockito.mock(Signature.class);
			Mockito.doThrow(new InvalidKeyException()).when(mockSigner)
				   .initVerify(Mockito.any(java.security.PublicKey.class));
			mockedSignature.when(() -> Signature.getInstance(Mockito.anyString())).thenReturn(mockSigner);
			boolean result = KeyManager.verify(data, signature, publicKey);
			Assertions.assertFalse(result);
		}
	}


	@Test
	void testVerifyWithSignatureException() throws SignatureException {
		try (MockedStatic<Signature> mockedSignature = Mockito.mockStatic(Signature.class)) {
			Signature mockSigner = Mockito.mock(Signature.class);
			Mockito.when(mockSigner.verify(Mockito.any(byte[].class)))
				   .thenThrow(new SignatureException("Signature exception"));
			mockedSignature.when(() -> Signature.getInstance(Mockito.anyString())).thenReturn(mockSigner);
			boolean result = KeyManager.verify(data, signature, publicKey);
			Assertions.assertFalse(result);
		}
	}
}