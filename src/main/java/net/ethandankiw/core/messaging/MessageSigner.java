package net.ethandankiw.core.messaging;

import java.time.Instant;
import java.util.Map;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.crypto.KeyManager;

public class MessageSigner {

	public static final Logger logger = LoggerFactory.getLogger(MessageSigner.class);


	private MessageSigner() {
	}


	public static @Nullable Map.Entry<String, Long> sign(@NotNull String data) {
		// Attempt to sign the data using the key manager
		String signature = KeyManager.sign(data);

		// If the data could not be signed
		if (signature == null) {
			logger.error("Unable to sign the data");
			return null;
		}

		// Get the Unix timestamp of the data signing
		Long timestamp = Instant.now().getEpochSecond();

		// Return a map entry for the signature and timestamp
		return Map.entry(signature, timestamp);
	}
}

