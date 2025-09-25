package core.utils.base64;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import net.ethandankiw.core.utils.Base64Utils;

class EncodeTest {

	@Test
	void testValidEncode() {
		String str = "hello";
		byte[] bytes = str.getBytes();
		byte[] result = Base64Utils.encode(bytes);
		Assertions.assertArrayEquals("aGVsbG8=".getBytes(), result);
	}


	@Test
	void testEmptyEncode() {
		String str = "";
		byte[] bytes = str.getBytes();
		byte[] result = Base64Utils.encode(bytes);
		Assertions.assertNull(result);
	}
}