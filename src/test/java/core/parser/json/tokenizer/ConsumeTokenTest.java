package core.parser.json.tokenizer;

import net.ethandankiw.core.parser.json.JsonTokenizer;
import net.ethandankiw.data.enums.JsonTokenType;
import net.ethandankiw.data.tokens.JsonToken;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Test suite for the {@link JsonTokenizer#consumeToken()} method.
 */
class ConsumeTokenTest {

	/**
	 * Tests the consumption of a single, simple token.
	 */
	@Test
	void testConsumeTokenValid() {
		// A string with a single token.
		JsonTokenizer tokenizer = new JsonTokenizer("{");
		JsonToken token = tokenizer.consumeToken();

		// Assert that the consumed token is not null and has the correct type.
		Assertions.assertNotNull(token);
		Assertions.assertEquals(JsonTokenType.LEFT_BRACE, token.type());
	}

	/**
	 * Tests consuming tokens sequentially from a JSON string.
	 */
	@Test
	void testConsumeTokenSequentially() {
		// A simple JSON string to consume token by token.
		JsonTokenizer tokenizer = new JsonTokenizer("{\"key\":\"value\"}");

		// Consume each token and assert its type.
		Assertions.assertEquals(JsonTokenType.LEFT_BRACE, tokenizer.consumeToken().type());
		Assertions.assertEquals(JsonTokenType.STRING, tokenizer.consumeToken().type());
		Assertions.assertEquals(JsonTokenType.COLON, tokenizer.consumeToken().type());
		Assertions.assertEquals(JsonTokenType.STRING, tokenizer.consumeToken().type());
		Assertions.assertEquals(JsonTokenType.RIGHT_BRACE, tokenizer.consumeToken().type());
	}

	/**
	 * Tests consuming from an empty input string.
	 * Expects null as there are no tokens to consume.
	 */
	@Test
	void testConsumeTokenEmpty() {
		// An empty tokenizer.
		JsonTokenizer tokenizer = new JsonTokenizer("");
		JsonToken token = tokenizer.consumeToken();

		// Assert that consuming from an empty tokenizer returns null.
		Assertions.assertNull(token);
	}
}