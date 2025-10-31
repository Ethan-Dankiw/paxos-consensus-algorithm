package net.ethandankiw.core.utils;

import java.util.concurrent.TimeUnit;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TimeUtils {

	public static final Logger logger = LoggerFactory.getLogger(TimeUtils.class);


	private TimeUtils() {
	}


	public static @NotNull Long now() {
		return System.currentTimeMillis();
	}


	public static @Nullable Integer convertToMilliseconds(int value, @NotNull TimeUnit unit) {
		// If the value to convert is 0
		if (value <= 0) {
			return 0;
		}

		// Define the converted duration value
		int duration;

		// Convert the duration value to milliseconds based on the provided unit
		switch (unit) {
			case MILLISECONDS -> duration = value;
			case SECONDS -> duration = value * 1000;
			case MINUTES -> duration = value * 60 * 1000;
			default -> {
				logger.error("Invalid unit conversion for timeout duration");
				return null;
			}
		}

		// Return the converted value in milliseconds
		return duration;
	}

}
