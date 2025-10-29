package core.message.signer;

import net.ethandankiw.core.crypto.KeyManager;
import net.ethandankiw.core.messaging.MessageSecurity;
import net.ethandankiw.data.records.message.MessageSignature;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class SignTest {
	// Generate cryptographic keys once for all tests in this class.
	@BeforeAll
	static void setup() {
		KeyManager.generateKeys();
	}

	// Tests that a string can be successfully signed.
	@Test
	void testSignString() {
		MessageSignature signature = MessageSecurity.signData("test data");
		Assertions.assertNotNull(signature);
	}
}