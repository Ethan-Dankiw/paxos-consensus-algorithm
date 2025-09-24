package net.ethandankiw.core.utils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Base64Utils {

	public static final Logger logger = LoggerFactory.getLogger(Base64Utils.class);

	// Stored Base64 encoder and decoder
	private static final Base64.Encoder encoder = Base64.getEncoder();
	private static final Base64.Decoder decoder = Base64.getDecoder();


	private Base64Utils() {
	}


	/**
	 * Encodes a plain text string to Base64-encoded bytes using UTF-8.
	 *
	 * @param data Non-null string to encode.
	 * @return Base64-encoded bytes or {@code null} if the input is empty.
	 */
	public static byte @Nullable [] encode(@NotNull String data) {
		if (data.isEmpty()) {
			logger.error("Unable to encode string as there is nothing to encode");
			return null;
		}
		// Convert string to bytes (UTF-8) and encode
		return encoder.encode(data.getBytes(StandardCharsets.UTF_8));
	}


	/**
	 * Encodes raw bytes to a Base64 string.
	 *
	 * @param data Non-null byte array to encode.
	 * @return Base64-encoded string or {@code null} if the input is empty.
	 */
	public static @Nullable String encodeToString(byte @NotNull [] data) {
		if (data.length == 0) {
			logger.error("Unable to encode data to a string as there is no data to convert");
			return null;
		}
		return encoder.encodeToString(data);
	}


	/**
	 * Encodes raw bytes to Base64-encoded bytes.
	 *
	 * @param data Non-null byte array to encode.
	 * @return Base64-encoded bytes or {@code null} if the input is empty.
	 */
	public static byte @Nullable [] encode(byte @NotNull [] data) {
		if (data.length == 0) {
			logger.error("Unable to encode byte array as there is nothing to encode");
			return null;
		}
		return encoder.encode(data);
	}


	/**
	 * Decodes a Base64-encoded string to raw bytes.
	 *
	 * @param data Non-null Base64 string.
	 * @return Decoded bytes or {@code null} if the input is blank or invalid.
	 */
	public static byte @Nullable [] decode(@NotNull String data) {
		if (data.isBlank()) {
			logger.error("Unable to decode string as there is nothing to decode");
			return null;
		}
		try {
			return decoder.decode(data);
		} catch (IllegalArgumentException e) {
			logger.error("Invalid Base64 string: {}", data, e);
			return null;
		}
	}


	/**
	 * Decodes a Base64-encoded string to the original UTF-8 string.
	 *
	 * @param data Non-null Base64 string.
	 * @return Decoded string or {@code null} if decoding fails.
	 */
	public static @Nullable String decodeToString(@NotNull String data) {
		byte[] bytes = decode(data);
		if (bytes == null) {
			return null;
		}
		return new String(bytes, StandardCharsets.UTF_8);
	}


	/**
	 * Decodes Base64-encoded bytes to raw bytes.
	 *
	 * @param data Non-null byte array containing Base64 text data.
	 * @return Decoded bytes or {@code null} if the input is empty or invalid.
	 */
	public static byte @Nullable [] decode(byte @NotNull [] data) {
		if (data.length == 0) {
			logger.error("Unable to decode byte array as there is nothing to decode");
			return null;
		}
		try {
			return decoder.decode(data);
		} catch (IllegalArgumentException e) {
			logger.error("Invalid Base64 byte array: {}", new String(data, StandardCharsets.UTF_8), e);
			return null;
		}
	}
}
