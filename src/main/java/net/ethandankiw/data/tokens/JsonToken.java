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
	/**
	 * Stringifies the JSON token
	 *
	 * @return stringified JSON token
	 */
	public @NotNull String toString() {
		return String.format("%s: %s", this.type().name(), this.value());
	}
}
