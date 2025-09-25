package core.utils.base64;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import net.ethandankiw.core.utils.Base64Utils;

class DecodeTest {

	@Test
	void testValidDecode() {
		String str = "aGVsbG8=";
		byte[] bytes = str.getBytes(StandardCharsets.UTF_8);
		byte[] result = Base64Utils.decode(bytes);
		Assertions.assertArrayEquals("hello".getBytes(), result);
	}


	@Test
	void testInvalidDecode() {
		String str = "not-base64";
		byte[] bytes = str.getBytes(StandardCharsets.UTF_8);
		byte[] result = Base64Utils.decode(bytes);
		Assertions.assertNull(result);
	}


	@Test
	void testBlankDecode() {
		String str = "   ";
		byte[] bytes = str.getBytes(StandardCharsets.UTF_8);
		byte[] result = Base64Utils.decode(bytes);
		Assertions.assertNull(result);
	}


	@Test
	void testEmptyDecode() {
		byte[] bytes = new byte[] {};
		byte[] result = Base64Utils.decode(bytes);
		Assertions.assertNull(result);
	}
}
