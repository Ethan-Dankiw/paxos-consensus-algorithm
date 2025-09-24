package net.ethandankiw.core.utils;

import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UuidUtils {

	public static final Logger logger = LoggerFactory.getLogger(UuidUtils.class);


	private UuidUtils() {
	}


	public static UUID generate() {
		return UUID.randomUUID();
	}


	public static @Nullable UUID generateFrom(@NotNull String uuid) {
		// If the string is empty
		if (uuid.isBlank()) {
			logger.debug("Unable to generate UUID from string as no value is present");
			return null;
		}

		try {
			// Attempt to generate a UUID from the string
			return UUID.fromString(uuid);
		} catch (IllegalArgumentException iae) {
			logger.debug("Unable to generate UUID as provided UUID string is in the incorrect format: {}", uuid);
			logger.error(iae.getMessage());
			return null;
		}
	}


	public static boolean verify(@NotNull String uuid) {
		// If the string is empty
		if (uuid.isBlank()) {
			logger.debug("Unable to verify UUID string as no value is present");
			return false;
		}

		try {
			// Attempt to generate a UUID from the string
			UUID.fromString(uuid);

			// UUID was generated, thus valid UUID string
			return true;
		} catch (IllegalArgumentException iae) {
			logger.debug("Unable to verify UUID string as it's in the incorrect format: {}", uuid);
			logger.error(iae.getMessage());
			return false;
		}
	}
}
