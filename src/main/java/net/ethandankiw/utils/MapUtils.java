package net.ethandankiw.utils;

import java.util.AbstractMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MapUtils {

	public static final Logger logger = LoggerFactory.getLogger(MapUtils.class);


	private MapUtils() {
	}



	public static @NotNull Map<String, String> splitLines(@NotNull List<String> lines, @NotNull String separator) {
		// Define the config key value map
		Map<String, String> config = new HashMap<>();

		// Loop over the lines in the config
		lines.forEach(line -> {
			// Attempt to split the config line based on equals sign
			Map.Entry<String, String> keyValue = MapUtils.splitLine(line, separator);

			// If invalid split
			if (keyValue == null) {
				logger.warn("Unable to split line: {}", line);
				return;
			}

			// Put the key value pair into the config map
			config.put(keyValue.getKey(), keyValue.getValue());
		});

		// Return the mapped config
		return config;
	}


	public static @Nullable Map.Entry<String, String> splitLine(@NotNull String line, @NotNull String separator) {
		// Check for invalid line
		if (line.isBlank()) {
			logger.warn("Unable to split key value pair for empty line");
			return null;
		}

		// Check for an invalid delim
		if (separator.isBlank()) {
			logger.warn("Unable to use empty delimiter");
			return null;
		}

		// Split the line using the separator
		String[] split = line.split(separator, 2);

		// If invalid number of values is split
		if (split.length != 2) {
			logger.warn("Unable to parse line: '{}' with delimiter '{}'", line, separator);
			return null;
		}

		// Get the key and value
		String key = split[0].trim()
							 .toLowerCase(Locale.ENGLISH);
		String value = split[1].trim();

		// Return a key value entry for a map
		return Map.entry(key, value);
	}
}
