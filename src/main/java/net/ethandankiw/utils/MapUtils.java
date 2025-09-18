package net.ethandankiw.utils;

import java.util.AbstractMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MapUtils {

	public static final Logger logger = LoggerFactory.getLogger(MapUtils.class);


	private MapUtils() {
	}


	public static @Nullable Map.Entry<String, String> splitKeyValue(@NotNull String line, @NotNull String delim) {
		// Check for invalid line
		if (line.isBlank()) {
			logger.warn("Unable to split key value pair for empty line");
			return null;
		}

		// Check for an invalid delim
		if (delim.isBlank()) {
			logger.warn("Unable to use empty delimiter");
			return null;
		}

		// Split the line using the delimiter
		String[] split = line.split(delim, 2);

		// If invalid number of values is split
		if (split.length != 2) {
			logger.warn("Unable to parse line: '{}' with delimiter '{}'", line, delim);
			return null;
		}

		// Get the key and value
		String key = split[0].trim()
							 .toLowerCase(Locale.ENGLISH);
		String value = split[1].trim();

		// Return a key value entry for a map
		return new AbstractMap.SimpleEntry<>(key, value);
	}
}
