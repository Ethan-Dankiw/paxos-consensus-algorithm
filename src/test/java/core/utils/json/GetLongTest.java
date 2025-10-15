package core.utils.json;

import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import net.ethandankiw.core.utils.JsonUtils;

class GetLongTest {

	private final Map<String, Object> testMap = Map.of("publicKey", 123L, "numberKey", 456, "wrongType", "value");


	@Test
	void testGetLongSuccess() {
		Long value = JsonUtils.getLong(testMap, "publicKey");
		Assertions.assertEquals(123L, value);
	}


	@Test
	void testGetLongFromNumber() {
		Long value = JsonUtils.getLong(testMap, "numberKey");
		Assertions.assertEquals(456L, value);
	}


	@Test
	void testGetLongKeyMissing() {
		Long value = JsonUtils.getLong(testMap, "missingKey");
		Assertions.assertNull(value);
	}


	@Test
	void testGetLongWrongType() {
		Long value = JsonUtils.getLong(testMap, "wrongType");
		Assertions.assertNull(value);
	}
}