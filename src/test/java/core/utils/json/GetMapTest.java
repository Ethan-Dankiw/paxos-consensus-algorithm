package core.utils.json;

import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import net.ethandankiw.core.utils.JsonUtils;

class GetMapTest {

	private final Map<String, Object> testMap = Map.of("key", Map.of("nested", "value"), "wrongType", 123);

	@Test
	void testGetMapSuccess() {
		Map<String, String> value = JsonUtils.getMap(testMap, "key");
		Assertions.assertNotNull(value);
		Assertions.assertEquals("value", value.get("nested"));
	}

	@Test
	void testGetMapKeyMissing() {
		Map<String, String> value = JsonUtils.getMap(testMap, "missingKey");
		Assertions.assertNull(value);
	}

	@Test
	void testGetMapWrongType() {
		Map<String, String> value = JsonUtils.getMap(testMap, "wrongType");
		Assertions.assertNull(value);
	}
}