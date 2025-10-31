package net.ethandankiw.nodes.client.threads;

import java.net.Socket;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.messaging.MessageHandler;
import net.ethandankiw.data.messages.heartbeat.HeartbeatRequest;
import net.ethandankiw.data.messages.heartbeat.HeartbeatSuccess;
import net.ethandankiw.data.records.server.ServerConnection;
import net.ethandankiw.data.threads.ThreadPool;
import net.ethandankiw.nodes.client.CouncilMember;

public class ClientHeartbeatThread {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(ClientHeartbeatThread.class);

	// Create a thread pool that handles incoming heartbeats from the server
	// 20x threads in-case heartbeat processing takes a while
	private static final @NotNull ThreadPool pool = new ThreadPool(getName(), 20);


	/**
	 * Private Constructor
	 */
	private ClientHeartbeatThread() {
	}


	/**
	 * Helper method for getting the simple name of the thread
	 *
	 * @return the name of the thread, e.g. "{@link #ClientHeartbeatThread}"
	 */
	public static @NotNull String getName() {
		return ClientHeartbeatThread.class.getSimpleName();
	}

	/**
	 * Handle a heartbeat message in the heartbeat thread pool
	 *
	 * @param connection the socket the message was received from
	 * @param message the heartbeat message that was received
	 */
	public static void handleHeartbeatMessage(@NotNull ServerConnection connection, @NotNull HeartbeatRequest message) {
		// Submit a task to the heartbeat thread pool to handle the heartbeat request
		boolean submitted = pool.execute(() -> {
			// Get the UUID of the receiver (this council member
			UUID receiver = CouncilMember.configManager.getNetworkUuid();

			// If the UUID does not exist for the receiver
			if (receiver == null) {
				logger.error("[{}] Cannot process heartbeat request as the receiver has not been assigned a network UUID", getName());
				return;
			}

			// Get the UUID of the sender
			UUID sender = message.getSender();

			// Log the received message
			logger.trace("Received heartbeat request from {}", sender);

			// Create a heartbeat response
			HeartbeatSuccess response = new HeartbeatSuccess(receiver, sender);

			// Send it back to the server
			boolean sent = MessageHandler.sendMessage(response, connection.serverConnection());

			// If the message could not be sent
			if (!sent) {
				logger.error("[{}] Heartbeat response could not be sent back to {}", getName(), sender);
				return;
			}

			// Log that a heartbeat response was sent
			logger.trace("Heartbeat success response sent back to {}", sender);
		});

		// If the task could not be submitted
		if (!submitted) {
			logger.warn("[{}] Unable to submit the heartbeat task to the thread pool", getName());
		}
	}

	/**
	 * Shutdown the heartbeat thread
	 *
	 * @return true if shutdown successfully, false otherwise
	 */
	public static boolean shutdown() {
		// Attempt to shut down the heartbeat thread pool
		boolean shutdown = pool.shutdown();

		// If the thread pool could not be shutdown
		if (!shutdown) {
			logger.warn("Unable to shutdown the heartbeat thread pool");
			return false;
		}

		// Return shutdown success
		return true;
	}
}