package net.ethandankiw.core.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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
	 * @param json the JSON map to read from (cannot be {@code null})
	 * @param key the property name to look up (cannot be {@code null})
	 * @return the value as a {@code String}, or {@code null} if the publicKey is missing or the value is not a string.
	 * Logs a descriptive error if the type is wrong.
	 */
	public static @Nullable String getString(@NotNull Map<?, ?> json, @NotNull String key) {
		// Get the value from the json
		Object value = json.get(key);

		// If the value is not a string
		if (!(value instanceof String str)) {
			logger.error("Expected string for publicKey '{}' but found {}", key, value);
			return null;
		}

		// Return the string
		return str;
	}


	/**
	 * Retrieve a numeric value from a parsed JSON map and return it as a {@code Long}.
	 *
	 * @param json the JSON map to read from (cannot be {@code null})
	 * @param key the property name to look up (cannot be {@code null})
	 * @return the value as a {@code Long}, or {@code null} if the publicKey is missing or cannot be converted to a
	 * number. Logs a descriptive error if the type is wrong.
	 */
	public static @Nullable Long getLong(@NotNull Map<?, ?> json, @NotNull String key) {
		// Get the value from the json
		Object value = json.get(key);

		// If the value is a long
		if (value instanceof Long longValue) {
			return longValue;
		}

		// If the value is a number
		if (value instanceof Number numberValue) {
			return numberValue.longValue();
		}

		// If the value is not a valid number
		logger.error("Expected long for publicKey '{}' but found {}", key, value);
		return null;
	}


	/**
	 * Retrieve a nested JSON object from a parsed JSON map and return it as a {@code Map<String,Object>}.
	 *
	 * @param json the JSON map to read from (cannot be {@code null})
	 * @param jsonKey the property name to look up (cannot be {@code null})
	 * @return the nested object as a {@code Map<String,Object>}, or {@code null} if the publicKey is missing or not a
	 * map. Logs a descriptive error if the type is wrong.
	 */
	public static @Nullable Map<String, String> getMap(@NotNull Map<?, ?> json, @NotNull String jsonKey) {
		// Get the value from the json
		Object jsonValue = json.get(jsonKey);

		// If the value, is not a map
		if (!(jsonValue instanceof Map<?, ?> map)) {
			logger.error("Expected map for publicKey '{}' but found {}", jsonKey, jsonValue);
			return null;
		}

		// Create a map with string publicKey and value
		Map<String, String> result = new HashMap<>();

		// Check that each value of the map, is a string publicKey and value
		for (Map.Entry<?, ?> entry : map.entrySet()) {
			// If the entry publicKey and value are not string
			if (!(entry.getKey() instanceof String key) || !(entry.getValue() instanceof String value)) {
				logger.error("Map does not have string publicKey and value");
				return null;
			}

			// Put the publicKey value on the map
			result.put(key, value);
		}

		// Return the result map
		return result;
	}


//	/**
//	 * Retrieve a nested JSON array from a parsed JSON map.
//	 *
//	 * @param json the JSON map to read from (cannot be {@code null})
//	 * @param jsonKey the property name to look up (cannot be {@code null})
//	 * @return the nested array as a {@code List<?>}, or {@code null} if the key is missing or not a List. Logs a
//	 * descriptive error if the type is wrong.
//	 */
//	public static @Nullable List<Object> getList(@NotNull Map<?, ?> json, @NotNull String jsonKey) {
//		// Get the value from the json
//		Object jsonValue = json.get(jsonKey);
//
//		// If the value is not a List
//		if (!(jsonValue instanceof List<?>)) {
//			logger.error("Expected list (JSON array) for key '{}' but found {}", jsonKey, jsonValue);
//			return null;
//		}
//
//		// Create an object list
//		return new ArrayList<>((List<?>) jsonValue);
//	}
}
