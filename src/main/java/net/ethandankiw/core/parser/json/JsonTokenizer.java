package net.ethandankiw.core.parser.json;

import java.util.ArrayList;
import java.util.List;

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
	// List of tokens
	private final List<JsonToken> tokens;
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

		// Create the list of tokens
		this.tokens = new ArrayList<>();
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
	 * Tokenize the input data into a {@link List<JsonToken>}
	 */
	public @Nullable List<JsonToken> start() {
		// Loop over the input data
		while (pointer < length) {
			// Get the type of the token for the current character
			JsonTokenType type = this.peekType();

			// If the type does not exist
			if (type == null) {
				logger.error("TokenType for the current character cannot be ascertained: {}", data[pointer]);
				return null;
			}

			// If the character is a format specifier
			if (isFormater(type)) {
				// Get the current character
				char current = this.consumeChar();

				// Create the JSON token for the current token
				JsonToken token = new JsonToken(type, String.valueOf(current));

				// DEBUG: Print the token
				logger.trace("Formatter Token: {}", token);

				// Put the token in the tokens list
				tokens.add(token);

				// Tokenize the next character
				continue;
			}

			// If the character indicates the start of a string
			if (type == JsonTokenType.STRING) {
				// Parse the string token
				JsonToken token = parseStringToken();

				// DEBUG: Print the token
				logger.trace("String Token: {}", token);

				// Put the token in the tokens list
				tokens.add(token);

				// Token the next character
				continue;
			}

			// If the character indicates the start of a number
			if (type == JsonTokenType.NUMBER) {
				// Parse the number token
				JsonToken token = parseNumberToken();

				// DEBUG: Print the token
				logger.trace("Number Token: {}", token);

				// Put the token in the tokens list
				tokens.add(token);

				// Token the next character
				continue;
			}
		}

		// Create an EOF token
		JsonToken token = new JsonToken(JsonTokenType.EOF, null);

		// Always append EOF to the tokens
		tokens.add(token);

		// Return the list of tokens
		return tokens;
	}


	/**
	 * Consume the current token
	 *
	 * @return {@link JsonToken}
	 */
	public @Nullable JsonToken consumeToken() {
		// Get the type of the token for the current character
		JsonTokenType type = this.peekType();

		// If the type does not exist
		if (type == null) {
			logger.error("Cannot consume token as token type is not valid: {}", data[pointer]);
			return null;
		}

		// If the character is a format specifier
		if (isFormater(type)) {
			// Get the current character
			char current = this.consumeChar();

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
			char current = this.consumeChar();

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
	 * @return {@link JsonToken} for the parsed string token
	 */
	private JsonToken parseNumberToken() {
		String value = parseNonStringToken();

		// Return the JSON string token
		return new JsonToken(JsonTokenType.NUMBER, value);
	}


	/**
	 * Parse an null token
	 *
	 * @return {@link JsonToken} for the parsed string token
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
			char current = this.consumeChar();

			// Add the character to the token value
			value.append(current);

			// Peek the next character in
			type = this.peekType();
		}

		// Return the JSON string token
		return value.toString();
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
	private char consumeChar() {
		// Get the current character from the input data
		char current = data[pointer];

		// Advance the pointer to the next character
		pointer += 1;

		// Return the character
		return current;
	}
}
