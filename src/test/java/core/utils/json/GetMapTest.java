package core.utils.json;

import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import net.ethandankiw.core.utils.JsonUtils;

class GetMapTest {

	private final Map<String, Object> testMap = Map.of("publicKey", Map.of("nested", "value"), "wrongType", 123);
	private final Map<Object, Object> invalidMap = Map.of("badMap", Map.of(1, 2));
	private final Map<Object, Object> validKeyInvalidValueMap = Map.of("badMap", Map.of("test", 2));
	private final Map<Object, Object> invalidKeyValidValueMap = Map.of("badMap", Map.of(1, "two"));


	@Test
	void testGetMapSuccess() {
		Map<String, String> value = JsonUtils.getMap(testMap, "publicKey");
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
	void testGetMapInvalidKeyValueType() {
		Map<String, String> value = JsonUtils.getMap(invalidMap, "badMap");
		Assertions.assertNull(value);
	}


	@Test
	void testGetMapValidKeyInvalidValueType() {
		Map<String, String> value = JsonUtils.getMap(validKeyInvalidValueMap, "badMap");
		Assertions.assertNull(value);
	}


	@Test
	void testGetMapInvalidKeyValidValueType() {
		Map<String, String> value = JsonUtils.getMap(invalidKeyValidValueMap, "badMap");
		Assertions.assertNull(value);
	}
}