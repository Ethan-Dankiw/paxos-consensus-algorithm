package core.utils.base64;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import net.ethandankiw.core.utils.Base64Utils;

class EncodeToStringTest {

	@Test
	void testEncodeToStringValid() {
		String result = Base64Utils.encodeToString("hello".getBytes());
		Assertions.assertEquals("aGVsbG8=", result);
	}


	@Test
	void testEncodeToStringEmptyBytes() {
		String result = Base64Utils.encodeToString(new byte[0]);
		Assertions.assertNull(result);
	}
}
