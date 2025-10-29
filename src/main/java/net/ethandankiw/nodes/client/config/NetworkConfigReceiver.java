package net.ethandankiw.nodes.client.config;

import java.net.Socket;
import java.security.PublicKey;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.messaging.MessageHandler;
import net.ethandankiw.data.messages.handshake.NetworkConfigMessage;
import net.ethandankiw.data.records.server.ServerConnection;

public class NetworkConfigReceiver {

	public static final Logger logger = LoggerFactory.getLogger(NetworkConfigReceiver.class);


	private NetworkConfigReceiver() {
	}


	/**
	 * Receives, verifies, and decrypts the NetworkConfigMessage from the server.
	 *
	 * @param connectionInfo The connection info containing the server's connection details
	 * @return The NetworkConfigMessage with a plaintext payload, or null if any step failed.
	 */
	public static @Nullable NetworkConfigMessage expectNetworkConfig(@NotNull ServerConnection connectionInfo) {
		// Get the socket connection to the server, and its public key
		Socket serverConnection = connectionInfo.serverConnection();
		PublicKey publicKey = connectionInfo.publicKey();

		// Receive a decrypted network config
		NetworkConfigMessage configMessage = (NetworkConfigMessage) MessageHandler.receiveMessage(serverConnection, publicKey);

		// If the message could not be received
		if (configMessage == null) {
			logger.error("Could not receive network config from server");
			return null;
		}

		// Check for mandatory decrypted fields
		if (configMessage.getRawConfig() == null) {
			logger.error("Decrypted config message is being network config");
			return null;
		}

		return configMessage;
	}
}