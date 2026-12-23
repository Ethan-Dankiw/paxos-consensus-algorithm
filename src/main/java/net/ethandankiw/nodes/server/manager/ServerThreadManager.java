package net.ethandankiw.nodes.server.manager;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.threads.BidirectionalLatch;
import net.ethandankiw.data.threads.ThreadPool;

public class ServerThreadManager {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(ServerThreadManager.class);

	// Define the thread count for the server
	// 	1x - Handle incoming client requests
	// 	1x - Handle the client heartbeat
	private static final int SERVER_THREAD_COUNT = 3;

	// Create a thread pool to handle the server related actions
	private final @Nullable ThreadPool pool;

	// Create a bidirectional latch that closes the pool when there are no tasks
	private final @NotNull BidirectionalLatch activeTasks;


	/**
	 * Public Constructor
	 */
	public ServerThreadManager() {
		// Log that the config manager is being created
		logger.trace("{} is being created...", getName());

		// Get the name of the thread manager class
		String name = ServerThreadManager.class.getSimpleName();

		// Create the required thread pool
		pool = new ThreadPool(name, SERVER_THREAD_COUNT);

		// Create the bidirectional latch
		activeTasks = new BidirectionalLatch(0);
	}


	/**
	 * Helper method that gets the name of this class
	 */
	public @NotNull String getName() {
		return ServerThreadManager.class.getSimpleName();
	}


	/**
	 * Helper method for executing a runnable task on the thread pool
	 */
	public boolean executeTask(@NotNull Runnable task) {
		// If the thread pool does not exist
		if (pool == null) {
			logger.error("[{}] Unable to execute task as the thread pool does not exist", getName());
			return false;
		}

		// Execute the task on the thread pool
		return pool.execute(() -> {
			// Increment the latch
			activeTasks.countUp();

			// Run the task
			task.run();

			// Count the latch down
			activeTasks.countDown();
		});
	}


	/**
	 * Shutdown the thread manager's thread pool gracefully.
	 *
	 * @return boolean for if the thread pool has been shut down
	 */
	public boolean shutdown() {
		// If the thread pool does not exist
		if (pool == null) {
			logger.warn("[{}] Unable to shutdown thread manager as the thread pool does not exist", getName());
			return false;
		}

		// Shutdown the pool
		return pool.shutdown();
	}


	/**
	 * Wait for all tasks to be completed
	 */
	public boolean autoShutdownOnTaskCompletion() {
		// If the thread pool does not exist
		if (pool == null) {
			logger.error("[{}] Unable to auto-shutdown thread manager as the thread pool does not exist", getName());
			return false;
		}

		// Create a new, unmanaged Thread for the shutdown monitoring logic.
		// This is crucial to avoid running the shutdown/awaitTermination logic on one of the pool's own threads.
		Thread shutdownMonitor = new Thread(() -> {
			// Wait for the latch to reach 0 (all operational tasks complete)
			activeTasks.await();

			// Shutdown the thread manager
			shutdown();
		}, "Server-AutoShutdown-Monitor");

		shutdownMonitor.setDaemon(true); // Prevents this monitor thread from keeping the JVM alive unnecessarily
		shutdownMonitor.start();

		// Log that the threads will auto shutdown
		logger.info("[{}] Auto-shutdown monitoring started on a separate thread", getName());

		// Return true as the monitor thread has been successfully launched
		return true;
	}
}