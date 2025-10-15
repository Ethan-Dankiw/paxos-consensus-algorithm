package net.ethandankiw.core.parser.json;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.enums.JsonTokenType;
import net.ethandankiw.data.tokens.JsonToken;

public class JsonParser {

	public static final Logger logger = LoggerFactory.getLogger(JsonParser.class);

	private JsonTokenizer tokenizer;


	public JsonParser() {
		// Intentionally left blank
	}


	/**
	 * Parse a JSON string into an object. The returned object can be a Map (for JSON objects), List (for JSON arrays),
	 * String, Long, Boolean, or null.
	 *
	 * @param string JSON string to parse.
	 * @return Parsed object, or null if parsing failed.
	 */
	public @Nullable Object parse(@NotNull String string) {
		// If there is no data to parse
		if (string.isBlank()) {
			logger.warn("Cannot parse JSON string as the input string does not contain any characters");
			return null;
		}

		// Remove whitespace characters from the input string
		String removedWhitespace = string.replaceAll("\\s", "");

		// Create a new tokenizer object
		tokenizer = new JsonTokenizer(removedWhitespace);

		// Parse the JSON string into an object using the tokenizer
		return parseValue();
	}


	/**
	 * Parse a value from the tokenizer. This method handles parsing of JSON objects, strings, numbers, booleans, and
	 * null.
	 *
	 * @return Parsed value, or null if parsing failed or if the value is null.
	 */
	private @Nullable Object parseValue() {
		// Look at the current token type without consuming
		JsonTokenType current = tokenizer.peekType();

		// If the current token is invalid
		if (current == null) {
			return null;
		}

		// Parse according to the type
		return switch (current) {
			case LEFT_BRACE -> parseObject();
			case STRING -> {
				// Consume the token
				JsonToken token = tokenizer.consumeToken();
				yield Objects.requireNonNull(Objects.requireNonNull(token).value());
			}
			case NUMBER -> {
				// Consume the token
				JsonToken token = tokenizer.consumeToken();
				yield Long.parseLong(Objects.requireNonNull(Objects.requireNonNull(token).value()));
			}
			case TRUTHY, FALSY -> {
				// Consume the token
				JsonToken token = tokenizer.consumeToken();
				yield Boolean.valueOf(Objects.requireNonNull(token).value());
			}
			case RIGHT_BRACE, LEFT_BRACKET, RIGHT_BRACKET, COLON, COMMA, NULL, EOF -> null;
		};
	}


	private @Nullable Map<String, Object> parseObject() {
		// Skip over the opening brace '{'
		tokenizer.consumeToken();

		// Create the object map
		Map<String, Object> obj = new HashMap<>();

		// Peek at the next token to see if it's an empty object
		JsonToken next = tokenizer.consumeToken();

		// If the next token is the close to the object
		if (next != null && next.type() == JsonTokenType.RIGHT_BRACE) {
			return obj;
		}

		// Define the current token
		JsonToken current = next;

		// While the current token is not an end brace '}'
		while (true) {
			// If the current token is not the start of the JSON string publicKey
			if (current == null || current.type() != JsonTokenType.STRING) {
				logger.error("Expected string publicKey in JSON object but found: {}", current);
				return null;
			}

			// Get the publicKey from the token
			String key = current.value();

			// Get the next token
			JsonToken colon = tokenizer.consumeToken();

			// If the colon does not exist
			if (colon == null || colon.type() != JsonTokenType.COLON) {
				logger.error("Expected ':' after publicKey {} but found: {}", key, colon);
				return null;
			}

			// Recursively parse the value of the JSON publicKey-value
			Object value = parseValue();

			// Put the publicKey-value onto the map
			obj.put(key, value);

			// After parsing, get the next token
			JsonToken after = tokenizer.consumeToken();

			// If the next token does not exist
			if (after == null) {
				logger.error("Unexpected end of JSON after publicKey: {}", key);
				return null;
			}

			// If the token after passing is a comma
			if (after.type() == JsonTokenType.COMMA) {
				// Another publicKey-value pair exists
				current = tokenizer.consumeToken();
			} else if (after.type() == JsonTokenType.RIGHT_BRACE) {
				// If at the end of the JSON object
				break;
			} else {
				logger.error("Expected , or } for publicKey {} but found {}", key, after);
				return null;
			}
		}

		// Return the parsed object
		return obj;
	}

}
