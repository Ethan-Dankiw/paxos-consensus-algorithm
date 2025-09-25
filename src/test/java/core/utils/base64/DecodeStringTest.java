package core.utils.base64;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import net.ethandankiw.core.utils.Base64Utils;

class DecodeStringTest {

	@Test
	void testDecodeValidString() {
		byte[] result = Base64Utils.decode("aGVsbG8=");
		Assertions.assertArrayEquals("hello".getBytes(), result);
	}


	@Test
	void testDecodeInvalidString() {
		byte[] result = Base64Utils.decode("not-base64");
		Assertions.assertNull(result);
	}


	@Test
	void testDecodeBlankString() {
		byte[] result = Base64Utils.decode("   ");
		Assertions.assertNull(result);
	}
}
