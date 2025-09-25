package core.utils.base64;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import net.ethandankiw.core.utils.Base64Utils;
import net.ethandankiw.core.utils.IntegerUtils;

class EncodeStringTest {
	@Test
	void testEncodeValidString() {
		byte[] result = Base64Utils.encode("hello");
		Assertions.assertArrayEquals("aGVsbG8=".getBytes(), result);
	}

	@Test
	void testEncodeEmptyString() {
		byte[] result = Base64Utils.encode("");
		Assertions.assertNull(result);
	}
}