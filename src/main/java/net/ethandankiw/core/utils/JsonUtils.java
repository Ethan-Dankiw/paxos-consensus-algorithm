package net.ethandankiw.core.utils;

import java.util.Map;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JsonUtils {

	public static final Logger logger = LoggerFactory.getLogger(JsonUtils.class);


	private JsonUtils() {
	}


	/**
	 * Retrieve a String value from a parsed JSON map.
	 *
	 * @param map the JSON map to read from (cannot be {@code null})
	 * @param key the property name to look up (cannot be {@code null})
	 * @return the value as a {@code String}, or {@code null} if the key is missing or the value is not a string. Logs a
	 * descriptive error if the type is wrong.
	 */
	public static @Nullable String getString(@NotNull Map<?, ?> map, @NotNull String key) {
		Object v = map.get(key);
		if (v instanceof String s) {
			return s;
		}
		logger.error("Expected string for key '{}' but found {}", key, v);
		return null;
	}


	/**
	 * Retrieve a numeric value from a parsed JSON map and return it as a {@code Long}.
	 *
	 * @param map the JSON map to read from (cannot be {@code null})
	 * @param key the property name to look up (cannot be {@code null})
	 * @return the value as a {@code Long}, or {@code null} if the key is missing or cannot be converted to a number.
	 * Logs a descriptive error if the type is wrong.
	 */
	public static @Nullable Long getLong(@NotNull Map<?, ?> map, @NotNull String key) {
		Object v = map.get(key);
		if (v instanceof Long l) {
			return l;
		}
		if (v instanceof Number n) {
			return n.longValue();
		}
		logger.error("Expected long for key '{}' but found {}", key, v);
		return null;
	}


	/**
	 * Retrieve a nested JSON object from a parsed JSON map and return it as a {@code Map<String,Object>}.
	 *
	 * @param map the JSON map to read from (cannot be {@code null})
	 * @param key the property name to look up (cannot be {@code null})
	 * @return the nested object as a {@code Map<String,Object>}, or {@code null} if the key is missing or not a map.
	 * Logs a descriptive error if the type is wrong.
	 */
	@SuppressWarnings("unchecked")
	public static @Nullable Map<String, String> getMap(@NotNull Map<?, ?> map, @NotNull String key) {
		Object v = map.get(key);
		if (v instanceof Map<?, ?> m) {
			try {
				return (Map<String, String>) m;
			} catch (ClassCastException e) {
				logger.error("Expected Map<String,Object> for key '{}' but found incompatible map", key);
				return null;
			}
		}
		logger.error("Expected map for key '{}' but found {}", key, v);
		return null;
	}
}
