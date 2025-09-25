package core.utils.base64;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import net.ethandankiw.core.utils.Base64Utils;

class DecodeToStringTest {

	@Test
	void testDecodeToStringValid() {
		String result = Base64Utils.decodeToString("aGVsbG8=");
		Assertions.assertEquals("hello", result);
	}


	@Test
	void testDecodeToStringInvalid() {
		String result = Base64Utils.decodeToString("not-base64");
		Assertions.assertNull(result);
	}
}
