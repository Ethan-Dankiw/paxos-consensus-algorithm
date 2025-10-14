package net.ethandankiw.nodes.server;

import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SuppressWarnings("ClassCanBeRecord")
public class ServerThreadPool {

	public static final Logger logger = LoggerFactory.getLogger(ServerThreadPool.class);

	// Create a thread pool to handle all the clients
	private final @NotNull ExecutorService executor;


	/**
	 * Initialise the thread pool with a fixed number of threads
	 */
	public ServerThreadPool(int threadCount) {
		executor = Executors.newFixedThreadPool(threadCount);
	}

	/**
	 * Submit a task to the thread pool to handle an already connected client socket.
	 * (Refactored from acceptClient)
	 *
	 * @param client The already accepted client socket to handle.
	 */
	public void handleClient(@NotNull Socket client) {
		// Submit a task to the thread pool
		executor.submit(() -> {
			try {
				// Handle the client connection
				ServerConnectionHandler.handleClientConnection(client);
			} catch (Exception e) {
				logger.error("An error occurred while handling a client connection.", e);
			}
		});
	}

	/**
	 * Shutdown the thread pool gracefully.
	 */
	public void shutdown() {
		executor.shutdown();
		logger.debug("Server thread pool has been shut down.");
	}
}
