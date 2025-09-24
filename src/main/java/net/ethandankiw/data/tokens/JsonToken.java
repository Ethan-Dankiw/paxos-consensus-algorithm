package net.ethandankiw.data.tokens;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import net.ethandankiw.data.enums.JsonTokenType;

@SuppressWarnings("ClassWithoutLogger")
public class JsonToken {

	// Type of the token
	private final JsonTokenType type;

	// Value of the token
	private final String value;


	// Constructor for the JSON Token
	public JsonToken(@NotNull JsonTokenType type, @Nullable String value) {
		this.type = type;
		this.value = value;
	}


	/**
	 * Return the type of the JSON token
	 * @return {@link JsonTokenType}
	 */
	public @NotNull JsonTokenType getType() {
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
