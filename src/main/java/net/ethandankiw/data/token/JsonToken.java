package net.ethandankiw.data.token;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings("ClassWithoutLogger")
public class JsonToken {

	// Type of the token
	private final TokenType type;

	// Value of the token
	private final String value;


	// Constructor for the JSON Token
	public JsonToken(@NotNull TokenType type, @Nullable String value) {
		this.type = type;
		this.value = value;
	}


	/**
	 * Return the type of the JSON token
	 * @return {@link TokenType}
	 */
	public @NotNull TokenType getType() {
		return type;
	}


	/**
	 * Return the value of the JSON token
	 * @return {@link String}
	 */
	public @Nullable String getValue() {
		return value;
	}

	/**
	 * Stringifies the JSON token
	 * @return stringified JSON token
	 */
	public @NotNull String toString() {
		return String.format("%s: %s", this.getType().name(), this.getValue());
	}
}
