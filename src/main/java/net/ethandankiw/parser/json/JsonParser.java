package net.ethandankiw.parser.json;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.token.JsonToken;

public class JsonParser {

	public static final Logger logger = LoggerFactory.getLogger(JsonParser.class);


	private JsonParser() {
	}


	public static @Nullable Object parseString(@NotNull String string) {
		// If there is no data to parse
		if (string.isBlank()) {
			logger.warn("Cannot parse JSON string as the input string does not contain any characters");
			return null;
		}

		// Remove whitespace characters from the input string
		String removedWhitespace = string.replaceAll("\\s", "");

		// Create a new tokenizer object
		JsonTokenizer tokenizer = new JsonTokenizer(removedWhitespace);

		// Tokenize the string
		List<JsonToken> tokens = tokenizer.start();

		// If the tokens could not be parsed
		if (tokens == null) {
			logger.error("Cannot tokenize JSON string");
			return null;
		}

		// DEBUG: Print the tokens
		for (JsonToken token : tokens) {
			logger.trace(token.toString());
		}

		// TODO: Implement tokenizer and parser

		// Return the parsed JSON object
		return null;
	}

}
