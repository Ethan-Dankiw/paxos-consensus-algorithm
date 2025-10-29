package net.ethandankiw.data.threads;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ThreadPool {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(ThreadPool.class);

	// Define the duration of the timeout used for graceful shutdown
	private static final long TIMEOUT_DURATION = 10;

	// Define the timeunit of the duration
	private static final @NotNull TimeUnit TIMEOUT_DURATION_UNIT = TimeUnit.SECONDS;

	// Display name of the thread pool
	private final @NotNull String displayName;

	// Define the executor server for a thread pool
	private final @NotNull ExecutorService pool;


	/**
	 * Create a thread pool
	 *
	 * @param name the display name of the thread pool
	 * @param threadCount the number of threads in the thread pool
	 */
	public ThreadPool(@NotNull String name, int threadCount) {
		// Set the display name of the thread pool
		displayName = name;

		// Create a thread pool for the defined number of threads
		pool = Executors.newFixedThreadPool(threadCount);
	}


	/**
	 * Submit a runnable task to the thread pool
	 *
	 * @param task the task to execute
	 * @return boolean for if the task was submitted to the thread pool
	 */
	public boolean execute(@NotNull Runnable task) {
		try {
			// Submit the runnable task to the thread pool for execution
			pool.submit(task);

			// Return that the task was submitted to the thread pool
			// NOTE: Returning `true` does not mean that the task has finished execution
			return true;
		} catch (RejectedExecutionException ree) {
			logger.error("[{}] Unable to execute the task as it was rejected", displayName);
		} catch (NullPointerException npe) {
			logger.error("[{}] Unable to execute the task as the task is null", displayName);
		}

		// Default to task execution failure
		return false;
	}


	/**
	 * Shutdown the thread pool gracefully or forcefully if graceful shutdown timeout elapses
	 *
	 * @return boolean for if the thread pool has been shut down
	 */
	public boolean shutdown() {
		try {
			// Log that the thread pool is being shutdown
			logger.trace("[{}] Shutting down the thread pool", displayName);

			// Shutdown the thread pool
			pool.shutdown();

			// Wait for submitted tasks to finish executing
			boolean finished = pool.awaitTermination(TIMEOUT_DURATION, TIMEOUT_DURATION_UNIT);

			// If all tasks finished execution before the timeout duration elapsed
			if (finished) {
				// Return that the thread pool has been shut down
				logger.trace("[{}] The thread pool has been gracefully shut down", displayName);
				return true;
			}

			// If the timeout duration elapsed before tasks could finish execution
			logger.error("[{}] Submitted tasks did not finish before timeout elapsed, forcing close", displayName);

			// Forcefully shutdown the thread pool
			pool.shutdownNow();

			// Return that the thread pool has been shut down
			logger.error("[{}] The thread pool has been forcefully shut down", displayName);
			return true;
		} catch (InterruptedException ie) {
			logger.error("Waiting for submitted tasks to finish executing was interrupted");
			Thread.currentThread().interrupt();
		}

		// Default to failed shutdown
		return false;
	}
}