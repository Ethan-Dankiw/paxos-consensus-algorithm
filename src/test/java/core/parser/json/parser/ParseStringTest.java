package core.parser.json.parser;

import java.util.Map;
import net.ethandankiw.core.parser.json.JsonParser;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Test suite for the {@link JsonParser#parse(String)} method.
 */
@SuppressWarnings("unchecked")
class ParseStringTest {

	/**
	 * Tests parsing of a valid JSON string with various data types.
	 */
	@Test
	void testParseStringValid() {
		// A valid JSON string with multiple key-value pairs.
		String json = "{\"key\":\"value\",\"number\":123,\"bool\":true}";

		// Create a json parser
		JsonParser parser = new JsonParser();

		// Parse the string.
		Object result = parser.parse(json);

		// Assert that the result is a Map.
		Assertions.assertInstanceOf(Map.class, result, "Valid JSON should parse to a Map.");
		Map<String, Object> map = (Map<String, Object>) result;

		// Assert the values are correct.
		Assertions.assertEquals("value", map.get("key"));
		Assertions.assertEquals(123L, map.get("number"));
		Assertions.assertEquals(true, map.get("bool"));
	}

	/**
	 * Tests parsing of a JSON string with a nested object.
	 */
	@Test
	void testParseStringNestedObject() {
		// A JSON string containing a nested object.
		String json = "{\"key\":\"value\",\"nested\":{\"nestedKey\":\"nestedValue\"}}";

		// Create a json parser
		JsonParser parser = new JsonParser();

		// Parse the string.
		Object result = parser.parse(json);
		Assertions.assertInstanceOf(Map.class, result);
		Map<String, Object> map = (Map<String, Object>) result;

		// Assert the nested object is a Map.
		Assertions.assertInstanceOf(Map.class, map.get("nested"));
		Map<String, Object> nestedMap = (Map<String, Object>) map.get("nested");

		// Assert the nested value is correct.
		Assertions.assertEquals("nestedValue", nestedMap.get("nestedKey"));
	}

	/**
	 * Tests parsing of an empty JSON object string "{}".
	 */
	@Test
	void testParseStringEmptyObject() {
		// An empty JSON object.
		String json = "{}";

		// Create a json parser
		JsonParser parser = new JsonParser();

		// Parse the string.
		Object result = parser.parse(json);
		Assertions.assertInstanceOf(Map.class, result);
		Map<String, Object> map = (Map<String, Object>) result;

		// Assert the resulting map is empty.
		Assertions.assertTrue(map.isEmpty(), "An empty JSON object should result in an empty map.");
	}

	/**
	 * Tests parsing of a blank string, which should return null.
	 */
	@Test
	void testParseStringBlank() {
		// A blank string.
		String json = "   ";

		// Create a json parser
		JsonParser parser = new JsonParser();

		// Parse the string.
		Object result = parser.parse(json);
		Assertions.assertNull(result, "A blank string should return null.");
	}

	/**
	 * Tests parsing of an invalid JSON string (missing comma).
	 * Expects null as the parser should handle the error gracefully.
	 */
	@Test
	void testParseStringInvalidJson() {
		// Malformed JSON (missing a comma).
		String json = "{\"key\":\"value\" \"anotherKey\":\"anotherValue\"}";

		// Create a json parser
		JsonParser parser = new JsonParser();

		// Parse the string.
		Object result = parser.parse(json);
		Assertions.assertNull(result, "Malformed JSON should return null.");
	}
}