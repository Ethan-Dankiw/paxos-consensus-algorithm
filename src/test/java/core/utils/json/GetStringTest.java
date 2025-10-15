package core.utils.json;

import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import net.ethandankiw.core.utils.JsonUtils;

class GetStringTest {

	private final Map<String, Object> testMap = Map.of("publicKey", "value", "wrongType", 123);


	@Test
	void testGetStringSuccess() {
		String value = JsonUtils.getString(testMap, "publicKey");
		Assertions.assertEquals("value", value);
	}


	@Test
	void testGetStringKeyMissing() {
		String value = JsonUtils.getString(testMap, "missingKey");
		Assertions.assertNull(value);
	}


	@Test
	void testGetStringWrongType() {
		String value = JsonUtils.getString(testMap, "wrongType");
		Assertions.assertNull(value);
	}
}