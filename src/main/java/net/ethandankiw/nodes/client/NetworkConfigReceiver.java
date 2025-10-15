package net.ethandankiw.nodes.client;

import java.net.Socket;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.messaging.MessageHandler;
import net.ethandankiw.data.messages.NetworkConfigMessage;
import net.ethandankiw.data.records.ServerConnection;

public class NetworkConfigReceiver {

	public static final Logger logger = LoggerFactory.getLogger(NetworkConfigReceiver.class);


	private NetworkConfigReceiver() {
	}


	/**
	 * Receives, verifies, and decrypts the NetworkConfigMessage from the server.
	 *
	 * @param connectionInfo The connection info containing the server's public key for verification.
	 * @param connection The active socket connection to the server.
	 * @return The NetworkConfigMessage with a plaintext payload, or null if any step failed.
	 */
	public static @Nullable NetworkConfigMessage receiveNetworkConfig(@NotNull ServerConnection connectionInfo, @NotNull Socket connection) {
		// Receive a decrypted network config
		NetworkConfigMessage configMessage = (NetworkConfigMessage) MessageHandler.receiveMessage(connection, connectionInfo.publicKey());

		// If the message could not be received
		if (configMessage == null) {
			logger.error("Could not receive network config from server");
			return null;
		}

		// Check for mandatory decrypted fields
		if (configMessage.getRawConfig() == null || configMessage.getRawReceiverUuid() == null) {
			logger.error("Decrypted message is missing required fields (config or receiver UUID).");
			return null;
		}

		return configMessage;
	}
}