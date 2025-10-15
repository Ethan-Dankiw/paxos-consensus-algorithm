package core.parser.json.tokenizer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import net.ethandankiw.core.parser.json.JsonTokenizer;
import net.ethandankiw.data.enums.JsonTokenType;
import net.ethandankiw.data.tokens.JsonToken;

class ConsumeTokenTest {

	// Tests the consumption of a single, simple token.
	@Test
	void testConsumeTokenValid() {
		// Creates a tokenizer with a single token.
		JsonTokenizer tokenizer = new JsonTokenizer("{");
		// Consumes the token.
		JsonToken token = tokenizer.consumeToken();

		// Asserts that the token is not null.
		Assertions.assertNotNull(token, "The consumed token should not be null.");
		// Asserts that the token has the correct type.
		Assertions.assertEquals(JsonTokenType.LEFT_BRACE, token.type(), "The token type should be LEFT_BRACE.");
	}


	// Tests consuming tokens sequentially from a JSON string.
	@Test
	void testConsumeTokenSequentially() {
		// Creates a tokenizer with a simple JSON string.
		JsonTokenizer tokenizer = new JsonTokenizer("{\"publicKey\":\"value\"}");

		// Consumes the first token and asserts its type.
		JsonToken firstToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.LEFT_BRACE, firstToken.type(), "The first token should be a LEFT_BRACE.");

		// Consumes the second token and asserts its type.
		JsonToken secondToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.STRING, secondToken.type(), "The second token should be a STRING.");

		// Consumes the third token and asserts its type.
		JsonToken thirdToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.COLON, thirdToken.type(), "The third token should be a COLON.");

		// Consumes the fourth token and asserts its type.
		JsonToken fourthToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.STRING, fourthToken.type(), "The fourth token should be a STRING.");

		// Consumes the fifth token and asserts its type.
		JsonToken fifthToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.RIGHT_BRACE, fifthToken.type(), "The fifth token should be a RIGHT_BRACE.");
	}


	// Tests consuming tokens sequentially from a JSON string.
	@Test
	void testConsumeTokenSequentiallyWithWhitespace() {
		// Creates a tokenizer with a simple JSON string.
		JsonTokenizer tokenizer = new JsonTokenizer("{    \"publicKey\":\"value\"}");

		// Consumes the first token and asserts its type.
		JsonToken firstToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.LEFT_BRACE, firstToken.type(), "The first token should be a LEFT_BRACE.");

		// Consumes the second token and asserts its type.
		JsonToken secondToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.STRING, secondToken.type(), "The second token should be a STRING.");

		// Consumes the third token and asserts its type.
		JsonToken thirdToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.COLON, thirdToken.type(), "The third token should be a COLON.");

		// Consumes the fourth token and asserts its type.
		JsonToken fourthToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.STRING, fourthToken.type(), "The fourth token should be a STRING.");

		// Consumes the fifth token and asserts its type.
		JsonToken fifthToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.RIGHT_BRACE, fifthToken.type(), "The fifth token should be a RIGHT_BRACE.");
	}


	// Tests consuming from an empty input string.
	@Test
	void testConsumeTokenEmpty() {
		// Creates a tokenizer with an empty string.
		JsonTokenizer tokenizer = new JsonTokenizer("");
		// Consumes the token.
		JsonToken token = tokenizer.consumeToken();

		// Asserts that the token is null for an empty string.
		Assertions.assertNull(token, "Consuming from an empty tokenizer should return null.");
	}


	// Tests consuming from an empty input string.
	@Test
	void testConsumeArrayToken() {
		// Creates a tokenizer with an empty string.
		JsonTokenizer tokenizer = new JsonTokenizer("[]");

		// Consumes the first token and asserts its type.
		JsonToken firstToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.LEFT_BRACKET, firstToken.type(), "The first token should be a LEFT_BRACKET.");

		// Consumes the second token and asserts its type.
		JsonToken secondToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.RIGHT_BRACKET, secondToken.type(), "The second token should be a RIGHT_BRACKET.");
	}


	@Test
	void testConsumeNumberToken() {
		// Creates a tokenizer with a number.
		JsonTokenizer tokenizer = new JsonTokenizer("{\"number\":123}");

		// Consumes the first token and asserts its type.
		JsonToken firstToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.LEFT_BRACE, firstToken.type(), "The first token should be a LEFT_BRACE.");

		// Consumes the second token and asserts its type.
		JsonToken secondToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.STRING, secondToken.type(), "The second token should be a STRING.");

		// Consumes the third token and asserts its type.
		JsonToken thirdToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.COLON, thirdToken.type(), "The third token should be a COLON.");

		// Consumes the fourth token and asserts its type.
		JsonToken fourthToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.NUMBER, fourthToken.type(), "The fourth token should be a NUMBER.");
		// Asserts that the token has the correct value.
		Assertions.assertEquals("123", fourthToken.value(), "Token value should be '123'.");

		// Consumes the fifth token and asserts its type.
		JsonToken fifthToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.RIGHT_BRACE, fifthToken.type(), "The fifth token should be a RIGHT_BRACE.");
	}


	@Test
	void testConsumeNullToken() {
		// Creates a tokenizer with a null value.
		JsonTokenizer tokenizer = new JsonTokenizer("{\"null\":null}");

		// Consumes the first token and asserts its type.
		JsonToken firstToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.LEFT_BRACE, firstToken.type(), "The first token should be a LEFT_BRACE.");

		// Consumes the second token and asserts its type.
		JsonToken secondToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.STRING, secondToken.type(), "The second token should be a STRING.");

		// Consumes the third token and asserts its type.
		JsonToken thirdToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.COLON, thirdToken.type(), "The third token should be a COLON.");

		// Consumes the fourth token and asserts its type.
		JsonToken fourthToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.NULL, fourthToken.type(), "The fourth token should be a NULL.");
		// Asserts that the token has the correct value.
		Assertions.assertEquals("null", fourthToken.value(), "Token value should be 'null'.");

		// Consumes the fifth token and asserts its type.
		JsonToken fifthToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.RIGHT_BRACE, fifthToken.type(), "The fifth token should be a RIGHT_BRACE.");
	}


	@Test
	void testConsumeTrueToken() {
		// Creates a tokenizer with a true boolean value.
		JsonTokenizer tokenizer = new JsonTokenizer("{\"truthy\":true}");

		// Consumes the first token and asserts its type.
		JsonToken firstToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.LEFT_BRACE, firstToken.type(), "The first token should be a LEFT_BRACE.");

		// Consumes the second token and asserts its type.
		JsonToken secondToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.STRING, secondToken.type(), "The second token should be a STRING.");

		// Consumes the third token and asserts its type.
		JsonToken thirdToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.COLON, thirdToken.type(), "The third token should be a COLON.");

		// Consumes the fourth token and asserts its type.
		JsonToken fourthToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.TRUTHY, fourthToken.type(), "The fourth token should be a TRUTHY.");
		// Asserts that the token has the correct value.
		Assertions.assertEquals("true", fourthToken.value(), "Token value should be 'true'.");

		// Consumes the fifth token and asserts its type.
		JsonToken fifthToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.RIGHT_BRACE, fifthToken.type(), "The fifth token should be a RIGHT_BRACE.");
	}


	@Test
	void testConsumeFalseToken() {
		// Creates a tokenizer with a false boolean value.
		JsonTokenizer tokenizer = new JsonTokenizer("{\"falsy\":false}");

		// Consumes the first token and asserts its type.
		JsonToken firstToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.LEFT_BRACE, firstToken.type(), "The first token should be a LEFT_BRACE.");

		// Consumes the second token and asserts its type.
		JsonToken secondToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.STRING, secondToken.type(), "The second token should be a STRING.");

		// Consumes the third token and asserts its type.
		JsonToken thirdToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.COLON, thirdToken.type(), "The third token should be a COLON.");

		// Consumes the fourth token and asserts its type.
		JsonToken fourthToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.FALSY, fourthToken.type(), "The fourth token should be a FALSY.");
		// Asserts that the token has the correct value.
		Assertions.assertEquals("false", fourthToken.value(), "Token value should be 'false'.");

		// Consumes the fifth token and asserts its type.
		JsonToken fifthToken = tokenizer.consumeToken();
		Assertions.assertEquals(JsonTokenType.RIGHT_BRACE, fifthToken.type(), "The fifth token should be a RIGHT_BRACE.");
	}


	@Test
	void testConsumeUnterminatedString() {
		// Creates a tokenizer with an unterminated string.
		JsonTokenizer tokenizer = new JsonTokenizer("\"hello");
		// Consumes the token.
		JsonToken token = tokenizer.consumeToken();
		// Asserts that the token is null.
		Assertions.assertNull(token, "Token should be null for an unterminated string.");
	}


	@Test
	void testConsumeInvalidToken() {
		// Creates a tokenizer with an unterminated string.
		JsonTokenizer tokenizer = new JsonTokenizer("122");
		// Consumes the token.
		JsonToken token = tokenizer.consumeToken();
		// Asserts that the token is not null.
		Assertions.assertNotNull(token, "Token should be not null an number string.");
		Assertions.assertEquals("", token.value(), "Token value should be empty due to invalid token termination");
	}
}