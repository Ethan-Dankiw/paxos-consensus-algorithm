package net.ethandankiw.data.tokens;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import net.ethandankiw.data.enums.JsonTokenType;

/**
 * @param type Type of the token
 * @param value Value of the token
 */
@SuppressWarnings("ClassWithoutLogger")
public record JsonToken(JsonTokenType type, String value) {

	// Constructor for the JSON Token
	public JsonToken(@NotNull JsonTokenType type, @Nullable String value) {
		this.type = type;
		this.value = value;
	}


	/**
	 * Return the type of the JSON token
	 *
	 * @return {@link JsonTokenType}
	 */
	@Override
	public @NotNull JsonTokenType type() {
		return type;
	}


	/**
	 * Return the value of the JSON token
	 *
	 * @return {@link String}
	 */
	@Override
	public @Nullable String value() {
		return value;
	}


	/**
	 * Stringifies the JSON token
	 *
	 * @return stringified JSON token
	 */
	public @NotNull String toString() {
		return String.format("%s: %s", this.type().name(), this.value());
	}
}
