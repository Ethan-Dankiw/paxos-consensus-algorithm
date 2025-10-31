package core.crypto.keymanager;

import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import net.ethandankiw.core.crypto.KeyManager;

class GenerateKeysTest {

	// Tests that the keys are generated successfully.
	@Test
	void testGenerateKeys() {
		// Calls the generateKeys method and asserts that it returns true.
		boolean result = KeyManager.generateKeys();
		Assertions.assertTrue(result, "Key generation should return true.");
	}


	@Test
	void testGenerateKeysWithInvalidAlgorithm() {
		// Mock KeyPairGenerator to throw an exception
		try (MockedStatic<KeyPairGenerator> mocked = Mockito.mockStatic(KeyPairGenerator.class, Mockito.withSettings()
																									   .defaultAnswer(Mockito.CALLS_REAL_METHODS))) {
			mocked.when(() -> KeyPairGenerator.getInstance("RSA"))
				  .thenThrow(new NoSuchAlgorithmException("Algorithm not found"));

			// Call the method and assert that it returns false
			boolean result = KeyManager.generateKeys();
			Assertions.assertFalse(result, "Key generation should fail with an invalid algorithm.");
		}
	}
}