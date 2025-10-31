package net.ethandankiw.nodes.client.threads;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.threads.ThreadPool;

public class ClientThreadManager {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(ClientThreadManager.class);

	// Define the thread count for the server
	// 	1x - Handle heartbeat messages from the server
	// 	1x - Handle PAXOS algorithm
	// 	1x - Handle command listener
	private static final int SERVER_THREAD_COUNT = 3;

	// Create a thread pool to handle the server related actions
	private final @NotNull ThreadPool pool;


	/**
	 * Public Constructor
	 */
	public ClientThreadManager() {
		// Log that the config manager is being created
		logger.trace("ClientThreadManager is being created...");

		// Get the name of the thread manager class
		String name = ClientThreadManager.class.getCanonicalName();

		// Create the required thread pool
		pool = new ThreadPool(name, SERVER_THREAD_COUNT);
	}


	/**
	 * Helper method for executing a runnable task on the thread pool
	 */
	public boolean executeTask(@NotNull Runnable task) {
		// Execute the task on the thread pool
		return pool.execute(task);
	}

	/**
	 * Helper method for shutting down the thread pool
	 */
	public void shutdown() {
		// Shutdown the thread pool
		pool.shutdown();
	}
}