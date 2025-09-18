package net.ethandankiw.utils;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class IntegerUtils {

	public static final Logger logger = LoggerFactory.getLogger(IntegerUtils.class);


	private IntegerUtils() {
	}


	public static @Nullable Integer fromString(@Nullable String str) {
		// If the string does not exist or is empty
		if (str == null || str.isBlank()) {
			logger.error("Unable to parse string into integer: {}", str);
			return null;
		}

		try {
			// Attempt to parse a string into an integer
			return Integer.parseInt(str);
		} catch (NumberFormatException nfe) {
			logger.error("Invalid string to parse into integer: {}", str);
			return null;
		}
	}

}
