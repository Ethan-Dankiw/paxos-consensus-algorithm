package net.ethandankiw.core.utils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Utility methods for Base64 encoding and decoding using the standard RFC 4648 variant. All string conversions use
 * UTF-8.
 */
public final class Base64Utils {

	private static final Logger logger = LoggerFactory.getLogger(Base64Utils.class);

	/** Shared encoder for standard Base64. */
	private static final Base64.Encoder ENCODER = Base64.getEncoder();
	/** Shared decoder for standard Base64. */
	private static final Base64.Decoder DECODER = Base64.getDecoder();


	private Base64Utils() {
		// utility class; prevent instantiation
	}


	/**
	 * Encode a non-empty UTF-8 string to Base64-encoded bytes.
	 *
	 * @param data non-null text to encode.
	 * @return Base64-encoded bytes, or {@code null} if input is empty.
	 */
	public static byte @Nullable [] encode(@NotNull String data) {
		// Convert the string to bytes
		byte[] bytes = data.getBytes();

		// Encode the bytes
		return encode(bytes);
	}


	/**
	 * Encode raw bytes to a Base64 string.
	 *
	 * @param data non-null byte array to encode.
	 * @return Base64 string, or {@code null} if input is empty.
	 */
	public static @Nullable String encodeToString(byte @NotNull [] data) {
		// Encode the bytes
		byte[] encoded = encode(data);

		// If the encoded bytes do not exist
		if (encoded == null) {
			logger.error("Encoded byte array is null");
			return null;
		}

		// Convert the bytes to a string
		return new String(encoded, StandardCharsets.UTF_8);
	}


	/**
	 * Encode raw bytes to Base64-encoded bytes.
	 *
	 * @param data non-null byte array to encode.
	 * @return Base64-encoded bytes, or {@code null} if input is empty.
	 */
	public static byte @Nullable [] encode(byte @NotNull [] data) {
		// If there is no data to encode
		if (data.length == 0) {
			logger.warn("Nothing to encode");
			return null;
		}

		// Encode the bytes
		return ENCODER.encode(data);
	}


	/**
	 * Decode a Base64 string to raw bytes.
	 *
	 * @param data non-null Base64 string.
	 * @return decoded bytes, or {@code null} if blank or invalid.
	 */
	public static byte @Nullable [] decode(@NotNull String data) {
		// Convert the string to bytes
		byte[] bytes = data.getBytes();

		// Decode the bytes
		return decode(bytes);
	}


	/**
	 * Decode a Base64 string to a UTF-8 string.
	 *
	 * @param data non-null Base64 string.
	 * @return decoded UTF-8 string, or {@code null} if decoding fails.
	 */
	public static @Nullable String decodeToString(@NotNull String data) {
		// Decode the bytes
		byte[] decoded = decode(data);

		// If the decoded bytes do not exist
		if (decoded == null) {
			logger.error("Decoded byte array is null");
			return null;
		}

		// Convert the bytes to a string
		return new String(decoded, StandardCharsets.UTF_8);
	}


	/**
	 * Decode Base64-encoded bytes to raw bytes.
	 *
	 * @param data non-null byte array containing Base64 text data.
	 * @return decoded bytes, or {@code null} if input is empty or invalid.
	 */
	public static byte @Nullable [] decode(byte @NotNull [] data) {
		// If there is no data to decode
		if (data.length == 0) {
			logger.warn("Nothing to decode");
			return null;
		}

		try {
			// Attempt to decode the data
			return DECODER.decode(data);
		} catch (IllegalArgumentException e) {
			logger.error("Invalid Base64 byte array: {}", new String(data, StandardCharsets.UTF_8), e);
			return null;
		}
	}
}
