package net.ethandankiw.core.messaging;

import java.time.Instant;
import java.util.Map;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.crypto.KeyManager;
import net.ethandankiw.data.messages.GenericMessage;
import net.ethandankiw.data.records.MessageSignature;

public class MessageSigner {

	public static final Logger logger = LoggerFactory.getLogger(MessageSigner.class);


	private MessageSigner() {
	}


	public static @Nullable MessageSignature signPayload(@NotNull GenericMessage message) {
		// Serialize the message payload
		String payload = MessageSerializer.serializePayload(message.getPayload());

		// Sign the payload
		return sign(payload);
	}


	public static @Nullable MessageSignature sign(@NotNull String data) {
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
		return new MessageSignature(signature, timestamp);
	}
}

