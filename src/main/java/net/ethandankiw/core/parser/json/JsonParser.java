package net.ethandankiw.core.parser.json;

import java.time.Year;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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
			case LEFT_BRACKET -> parseArray();
			case STRING -> {
				// Consume the token
				JsonToken token = tokenizer.consumeToken();

				// If there is no token
				if (token == null) {
					yield null;
				}

				// Get the value of the token
				yield token.value();
			}
			case NUMBER -> {
				// Consume the token
				JsonToken token = tokenizer.consumeToken();

				// If there is no token
				if (token == null) {
					yield null;
				}

				// Get the value of the token
				String value = token.value();

				// Parse the value into a long
				yield Long.parseLong(value);
			}
			case TRUTHY, FALSY -> {
				// Consume the token
				JsonToken token = tokenizer.consumeToken();

				// If there is no token
				if (token == null) {
					yield null;
				}

				// Get the value of the token
				String value = token.value();

				// Value the boolean value of the token
				yield Boolean.valueOf(value);
			}
			case RIGHT_BRACE, RIGHT_BRACKET, COLON, COMMA, NULL, EOF -> {
				logger.error("Cannot parse JSON string as the input starts with invalid characters");
				yield null;
			}
		};
	}


	/**
	 * Parse a JSON array from the tokenizer.
	 *
	 * @return Parsed array as a List<Object>, or null if parsing failed.
	 */
	private @Nullable List<Object> parseArray() {
		// 1. Consume '['
		tokenizer.consumeToken();

		// Create the array list
		List<Object> array = new ArrayList<>();

		// 2. Look for ']' right away (empty array check)
		JsonTokenType peek = tokenizer.peekType();
		if (peek == JsonTokenType.RIGHT_BRACKET) {
			tokenizer.consumeToken(); // Consume ']'
			return array;
		}

		// 3. Loop to parse elements
		while (true) {
			// Recursively parse the value of the array element
			Object value = parseValue();

			// If the value could not be parsed
			if (value == null) {
				logger.error("Expected array value but found null or invalid token");
				return null;
			}

			// Add the value to the list
			array.add(value);

			// Check for delimiter or end
			JsonToken after = tokenizer.consumeToken();

			// If the next token does not exist
			if (after == null) {
				logger.error("Unexpected end of JSON after array element");
				return null;
			}

			// If the next token is a right brace ']'
			if (after.type() == JsonTokenType.RIGHT_BRACKET) {
				break;
			}

			// If the after token is not a comma ','
			if (after.type() != JsonTokenType.COMMA) {
				logger.error("Expected , or ] after array element but found {}", after);
				return null;
			}
		}

		// Return the parsed array
		return array;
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

			// If the next token is a right brace ']'
			if (after.type() == JsonTokenType.RIGHT_BRACE) {
				break;
			}

			// If the after token is not a comma ','
			if (after.type() != JsonTokenType.COMMA) {
				logger.error("Expected , or } after array element but found {}", after);
				return null;
			}

			// Another key-value pair exists
			current = tokenizer.consumeToken();
		}

		// Return the parsed object
		return obj;
	}

}
