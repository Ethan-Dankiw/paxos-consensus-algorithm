package core.utils.json;

import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import net.ethandankiw.core.utils.JsonUtils;

class GetMapTest {

	private final Map<String, Object> testMap = Map.of("key", Map.of("nested", "value"), "wrongType", 123);
	private final Map<Object, Object> invalidMap = Map.of("badMap", Map.of(1, 2));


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


	@Test
	void testGetMapInvalidType() {
		Map<String, String> value = JsonUtils.getMap(invalidMap, "badMap");
		Assertions.assertNull(value);
	}
}