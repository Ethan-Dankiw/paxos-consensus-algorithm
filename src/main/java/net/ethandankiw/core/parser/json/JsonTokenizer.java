package net.ethandankiw.core.parser.json;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.enums.JsonTokenType;
import net.ethandankiw.data.tokens.JsonToken;

public class JsonTokenizer {

	public static final Logger logger = LoggerFactory.getLogger(JsonTokenizer.class);

	// Input string to be tokenized
	private final char[] data;

	// Length of the input string
	private final int length;

	// Index to the current character in the input string
	private int pointer;


	/**
	 * Generate a tokenizer object used for parsing a string
	 *
	 * @param string Input string to be tokenized
	 */
	public JsonTokenizer(@NotNull String string) {
		// Strip any whitespace from the string
		String stripped = string.replaceAll("\\s", "");

		// Store the input data on the object
		this.data = stripped.toCharArray();

		// Store the length of the input data
		this.length = string.length();

		// Store the pointer to the first character
		this.pointer = 0;
	}


	/**
	 * Check if a character is a format specifier.
	 * <p>{</p>
	 * <p>}</p>
	 * <p>[</p>
	 * <p>]</p>
	 * <p>:</p>
	 * <p>,</p>
	 *
	 * @return boolean for if the character is a format specifier
	 */
	public static boolean isFormater(@NotNull JsonTokenType data) {
		return switch (data) {
			case LEFT_BRACE, RIGHT_BRACE, LEFT_BRACKET, RIGHT_BRACKET, COLON, COMMA -> true;
			default -> false;
		};
	}


	/**
	 * Map a character to a token
	 *
	 * @param data character to map to a token
	 * @return {@link JsonTokenType} for the character
	 */
	private static @Nullable JsonTokenType mapTokenType(char data) {
		return switch (data) {
			case '{' -> JsonTokenType.LEFT_BRACE;
			case '}' -> JsonTokenType.RIGHT_BRACE;
			case '[' -> JsonTokenType.LEFT_BRACKET;
			case ']' -> JsonTokenType.RIGHT_BRACKET;
			case ':' -> JsonTokenType.COLON;
			case ',' -> JsonTokenType.COMMA;
			case '\"', '\'' -> JsonTokenType.STRING;
			case '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', '-' -> JsonTokenType.NUMBER;
			case 't', 'T' -> JsonTokenType.TRUTHY;
			case 'f', 'F' -> JsonTokenType.FALSY;
			case 'n', 'N' -> JsonTokenType.NULL;
			default -> null;
		};
	}


	/**
	 * Consume the current token
	 *
	 * @return {@link JsonToken}
	 */
	public @Nullable JsonToken consumeToken() {
		// Skip over any whitespace
		skipWhitespace();

		// Get the type of the token for the current character
		JsonTokenType type = this.peekType();

		// If the type does not exist
		if (type == null) {
			logger.error("Cannot peek token as token type is not valid");
			return null;
		}

		// If the character is a format specifier
		if (isFormater(type)) {
			// Get the current character
			Character current = this.consumeChar();

			// If the character does not exist
			if (current == null) {
				logger.error("Cannot consume token as token type is not valid");
				return null;
			}

			// Create the JSON token for the current token
			return new JsonToken(type, String.valueOf(current));
		}

		// If the character indicates the start of a string
		if (type == JsonTokenType.STRING) {
			// Parse the string token
			return parseStringToken();
		}

		// If the character indicates the start of a number
		if (type == JsonTokenType.NUMBER) {
			// Parse the number token
			return parseNumberToken();
		}

		// If the character indicates the start of a null character
		if (type == JsonTokenType.NULL) {
			// Parse the number token
			return parseNullToken();
		}

		// If the character indicates the start of a null character
		if (type == JsonTokenType.TRUTHY) {
			// Parse the truthy token
			return parseTrueToken();
		}

		// If the character indicates the start of a null character
		if (type == JsonTokenType.FALSY) {
			// Parse the falsy token
			return parseFalseToken();
		}

		// Default to no known token
		return null;
	}


	/**
	 * Parse an entire string token
	 *
	 * @return {@link JsonToken} for the parsed string token
	 */
	private JsonToken parseStringToken() {
		// Create the string to hold the token value
		StringBuilder value = new StringBuilder();

		// Advance the pointer by one to skip of end quote character
		pointer += 1;

		// Get the type of the current character
		JsonTokenType type = this.peekType();

		// Loop until the next quote character has been found
		while (type != JsonTokenType.STRING) {
			// Get the current character (contents of the string)
			Character current = this.consumeChar();

			// If the character does not exist
			if (current == null) {
				logger.error("Cannot parse string token as token type is not valid");
				return null;
			}

			// Add the character to the token value
			value.append(current);

			// Peek the next character in
			type = this.peekType();
		}

		// Advance the pointer by one to skip of start quote character
		pointer += 1;

		// Return the JSON string token
		return new JsonToken(JsonTokenType.STRING, value.toString());
	}


	/**
	 * Parse an entire string token
	 *
	 * @return {@link JsonToken} for the parsed number token
	 */
	private JsonToken parseNumberToken() {
		String value = parseNonStringToken();

		// Return the JSON string token
		return new JsonToken(JsonTokenType.NUMBER, value);
	}


	/**
	 * Parse a Truthy token
	 *
	 * @return {@link JsonToken} for the parsed truthy token
	 */
	private JsonToken parseTrueToken() {
		String value = parseNonStringToken();

		// Return the JSON string token
		return new JsonToken(JsonTokenType.TRUTHY, value);
	}


	/**
	 * Parse a Truthy token
	 *
	 * @return {@link JsonToken} for the parsed truthy token
	 */
	private JsonToken parseFalseToken() {
		String value = parseNonStringToken();

		// Return the JSON string token
		return new JsonToken(JsonTokenType.FALSY, value);
	}


	/**
	 * Parse an null token
	 *
	 * @return {@link JsonToken} for the parsed null token
	 */
	private JsonToken parseNullToken() {
		// Create the string to hold the token value
		String value = parseNonStringToken();

		// Return the JSON string token
		return new JsonToken(JsonTokenType.NULL, value);
	}


	private @NotNull String parseNonStringToken() {
		// Create the string to hold the token value
		StringBuilder value = new StringBuilder();

		// Get the type of the current character
		JsonTokenType type = this.peekType();

		// Loop until the next quote character has been found
		while (type != JsonTokenType.COMMA && type != JsonTokenType.RIGHT_BRACE) {
			// Get the current character (contents of the string)
			Character current = this.consumeChar();

			// If the character does not exist
			if (current == null) {
				logger.error("Cannot parse non-string token as token type is not valid");
				return "";
			}

			// Add the character to the token value
			value.append(current);

			// Peek the next character in
			type = this.peekType();
		}

		// Return the JSON string token
		return value.toString();
	}


	/**
	 * Skip over any whitespace that is in the string
	 */
	private void skipWhitespace() {
		while (pointer < length && Character.isWhitespace(data[pointer])) {
			pointer++;
		}
	}


	/**
	 * Look at the current character that is being pointer to in the input data
	 * <p></p>
	 * NOTE: THIS {@code WILL NOT} ADVANCE THE CURRENT CHARACTER POINTER
	 *
	 * @return current character that is being pointed to
	 */
	public char peekChar() {
		return data[pointer];
	}


	/**
	 * Look at the token type of the current character that is being pointer to in the input data
	 * <p></p>
	 * NOTE: THIS {@code WILL NOT} ADVANCE THE CURRENT CHARACTER POINTER
	 *
	 * @return {@link JsonTokenType} for the current character that is being pointed to
	 */
	public @Nullable JsonTokenType peekType() {
		// If the pointer is at the end
		if (pointer >= length) {
			return null;
		}

		// Get the current character from the input data
		char current = data[pointer];

		// Map the character to a token type
		return mapTokenType(current);
	}


	/**
	 * Look at the current token in the input data
	 * <p></p>
	 * NOTE: THIS {@code WILL} ADVANCE THE CURRENT CHARACTER POINTER
	 *
	 * @return current character that is being pointed to
	 */
	private @Nullable Character consumeChar() {
		// If the pointer is at the end
		if (pointer >= length) {
			return null;
		}

		// Get the current character from the input data
		char current = data[pointer];

		// Advance the pointer to the next character
		pointer += 1;

		// Return the character
		return current;
	}
}
