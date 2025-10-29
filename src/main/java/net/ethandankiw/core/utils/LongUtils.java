package net.ethandankiw.core.utils;

import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LongUtils {

	public static final Logger logger = LoggerFactory.getLogger(LongUtils.class);


	private LongUtils() {
	}


	public static @Nullable Long fromString(@Nullable String str) {
		// If the string does not exist or is empty
		if (str == null || str.isBlank()) {
			logger.error("Unable to parse string into long: {}", str);
			return null;
		}

		try {
			// Attempt to parse a string into a long
			return Long.parseLong(str);
		} catch (NumberFormatException nfe) {
			logger.error("Invalid string to parse into long: {}", str);
			return null;
		}
	}

}