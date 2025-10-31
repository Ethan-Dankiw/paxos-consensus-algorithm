package data.tokens.jsontoken;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import net.ethandankiw.data.enums.JsonTokenType;
import net.ethandankiw.data.tokens.JsonToken;

class ToStringTest {

	// Tests the custom toString method for a token with a value.
	@Test
	void testToStringWithValue() {
		JsonToken token = new JsonToken(JsonTokenType.STRING, "hello");
		String expected = "STRING: hello";
		Assertions.assertEquals(expected, token.toString());
	}


	// Tests the custom toString method for a token with a null value.
	@Test
	void testToStringWithNullValue() {
		JsonToken token = new JsonToken(JsonTokenType.LEFT_BRACE, null);
		String expected = "LEFT_BRACE: null";
		Assertions.assertEquals(expected, token.toString());
	}
}