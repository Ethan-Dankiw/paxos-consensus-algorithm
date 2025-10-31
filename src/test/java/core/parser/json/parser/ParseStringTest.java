package core.parser.json.parser;

import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import net.ethandankiw.core.parser.json.JsonParser;

@SuppressWarnings("unchecked")
class ParseStringTest {

	// Tests parsing of a valid JSON string with various data types.
	@Test
	void testParseStringValid() {
		// Defines a valid JSON string.
		String json = "{\"publicKey\":\"value\",\"number\":123,\"bool\":true}";

		// Creates a new JsonParser instance.
		JsonParser parser = new JsonParser();

		// Parses the JSON string into an object.
		Object result = parser.parse(json);

		// Asserts that the result is a Map.
		Assertions.assertInstanceOf(Map.class, result, "Valid JSON should parse to a Map.");
		Map<String, Object> map = (Map<String, Object>) result;

		// Asserts that the string value is correct.
		Assertions.assertEquals("value", map.get("publicKey"), "The value of 'publicKey' should be 'value'");
		// Asserts that the number value is correct.
		Assertions.assertEquals(123L, map.get("number"), "The value of 'number' should be 123");
		// Asserts that the boolean value is correct.
		Assertions.assertEquals(true, map.get("bool"), "The value of 'bool' should be true");
	}


	// Tests parsing of a JSON string with a nested object.
	@Test
	void testParseStringNestedObject() {
		// Defines a JSON string with a nested object.
		String json = "{\"publicKey\":\"value\",\"nested\":{\"nestedKey\":\"nestedValue\"}}";

		// Creates a new JsonParser instance.
		JsonParser parser = new JsonParser();

		// Parses the JSON string.
		Object result = parser.parse(json);
		// Asserts that the result is a Map.
		Assertions.assertInstanceOf(Map.class, result, "The parsed result should be a Map.");
		Map<String, Object> map = (Map<String, Object>) result;

		// Asserts that the nested object is also a Map.
		Assertions.assertInstanceOf(Map.class, map.get("nested"), "The nested object should be a Map.");
		Map<String, Object> nestedMap = (Map<String, Object>) map.get("nested");

		// Asserts that the value within the nested object is correct.
		Assertions.assertEquals("nestedValue", nestedMap.get("nestedKey"), "The nested value should be 'nestedValue'");
	}


	// Tests parsing of an empty JSON object string "{}".
	@Test
	void testParseStringEmptyObject() {
		// Defines an empty JSON object string.
		String json = "{}";

		// Creates a new JsonParser instance.
		JsonParser parser = new JsonParser();

		// Parses the JSON string.
		Object result = parser.parse(json);
		// Asserts that the result is a Map.
		Assertions.assertInstanceOf(Map.class, result, "The parsed result should be a Map.");
		Map<String, Object> map = (Map<String, Object>) result;

		// Asserts that the resulting map is empty.
		Assertions.assertTrue(map.isEmpty(), "An empty JSON object should result in an empty map.");
	}


	// Tests parsing of an empty JSON object string "{}".
	@Test
	void testParseStringNull() {
		// Defines an empty JSON object string.
		String json = "null";

		// Creates a new JsonParser instance.
		JsonParser parser = new JsonParser();

		// Parses the JSON string.
		Object result = parser.parse(json);

		// Asserts that the result is null for a blank string.
		Assertions.assertNull(result, "A string containing just 'null' should return null.");
	}


	@Test
	void testParseWithOnlyOpeningBrace() {
		// Defines a JSON string that ends prematurely.
		String json = "{";
		// Creates a new JsonParser instance.
		JsonParser parser = new JsonParser();
		// Parses the JSON string.
		Object result = parser.parse(json);
		// Asserts that the parsing fails and returns null.
		Assertions.assertNull(result, "Parsing should fail with an unexpected end of JSON.");
	}


	@Test
	void testParseWithMissingColonAndValue() {
		// Defines a JSON string that is missing a colon and value after the publicKey.
		String json = "{\"publicKey\"}";
		// Creates a new JsonParser instance.
		JsonParser parser = new JsonParser();
		// Parses the JSON string.
		Object result = parser.parse(json);
		// Asserts that the parsing fails and returns null.
		Assertions.assertNull(result, "Parsing should fail when a colon and value are missing after a publicKey.");
	}


	@Test
	void testParseWithInvalidAfterObjectKey() {
		// Defines a JSON string that is missing a colon and value after the publicKey.
		String json = "{\"publicKey\"|}";
		// Creates a new JsonParser instance.
		JsonParser parser = new JsonParser();
		// Parses the JSON string.
		Object result = parser.parse(json);
		// Asserts that the parsing fails and returns null.
		Assertions.assertNull(result, "Parsing should fail when a colon and value are missing after a publicKey.");
	}


	@Test
	void testParseWithTrailingComma() {
		// Defines a JSON string with a trailing comma.
		String json = "{\"publicKey\":\"value\",}";
		// Creates a new JsonParser instance.
		JsonParser parser = new JsonParser();
		// Parses the JSON string.
		Object result = parser.parse(json);
		// Asserts that the parsing fails and returns null.
		Assertions.assertNull(result, "Parsing should fail with a trailing comma.");
	}


	// Tests parsing of an empty JSON object string "{}".
	@Test
	void testParseStringOnlyEndBrace() {
		// Defines an empty JSON object string.
		String json = "}";

		// Creates a new JsonParser instance.
		JsonParser parser = new JsonParser();

		// Parses the JSON string.
		Object result = parser.parse(json);

		// Asserts that the result is null for a blank string.
		Assertions.assertNull(result, "A end brace string without start brace should return null.");
	}


	// Tests parsing of a blank string.
	@Test
	void testParseStringBlank() {
		// Defines a blank string.
		String json = "   ";

		// Creates a new JsonParser instance.
		JsonParser parser = new JsonParser();

		// Parses the JSON string.
		Object result = parser.parse(json);

		// Asserts that the result is null for a blank string.
		Assertions.assertNull(result, "A blank string should return null.");
	}


	// Tests that the parser can bypass the isBlank() check when it is mocked to return false.
	@Test
	void testParseStringWithInvalidFirstToken() {
		// Define an invalid json string that has no matching token
		String json = "invalid";

		// Creates a new JsonParser instance.
		JsonParser parser = new JsonParser();

		// Parses the JSON string.
		Object result = parser.parse(json);

		// Asserts that the result is null for an invalid string.
		Assertions.assertNull(result, "An invalid string should return null.");
	}


	// Tests parsing of an invalid JSON string.
	@Test
	void testParseStringInvalidJson() {
		// Defines a malformed JSON string.
		String json = "{\"publicKey\":\"value\" \"anotherKey\":\"anotherValue\"}";

		// Creates a new JsonParser instance.
		JsonParser parser = new JsonParser();

		// Parses the JSON string.
		Object result = parser.parse(json);
		// Asserts that the result is null for malformed JSON.
		Assertions.assertNull(result, "Malformed JSON should return null.");
	}


	@Test
	void testParseWithMissingColon() {
		// Defines a JSON string that is missing a colon between a publicKey and value.
		String json = "{\"publicKey\"\"value\"}";
		// Creates a new JsonParser instance.
		JsonParser parser = new JsonParser();
		// Parses the JSON string.
		Object result = parser.parse(json);
		// Asserts that the parsing fails and returns null.
		Assertions.assertNull(result, "Parsing should fail when a colon is missing.");
	}


	@Test
	void testParseWithUnexpectedEndOfJson() {
		// Defines a JSON string that ends prematurely.
		String json = "{\"publicKey\":\"value\"";
		// Creates a new JsonParser instance.
		JsonParser parser = new JsonParser();
		// Parses the JSON string.
		Object result = parser.parse(json);
		// Asserts that the parsing fails and returns null.
		Assertions.assertNull(result, "Parsing should fail with an unexpected end of JSON.");
	}


	@Test
	void testParseWithInvalidTokenAfterValue() {
		// Defines a JSON string with an invalid token after a publicKey-value pair.
		String json = "{\"publicKey\":\"value\";}";
		// Creates a new JsonParser instance.
		JsonParser parser = new JsonParser();
		// Parses the JSON string.
		Object result = parser.parse(json);
		// Asserts that the parsing fails and returns null.
		Assertions.assertNull(result, "Parsing should fail with an invalid token after a value.");
	}


	@Test
	void testParseWithNonStringKey() {
		// Defines a JSON string where a publicKey is not a string.
		String json = "{123:\"value\"}";
		// Creates a new JsonParser instance.
		JsonParser parser = new JsonParser();
		// Parses the JSON string.
		Object result = parser.parse(json);
		// Asserts that the parsing fails and returns null.
		Assertions.assertNull(result, "Parsing should fail when a publicKey is not a string.");
	}
}