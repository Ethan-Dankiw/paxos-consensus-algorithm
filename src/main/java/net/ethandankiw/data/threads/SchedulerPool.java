package net.ethandankiw.data.threads;

import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SchedulerPool {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(SchedulerPool.class);

	// Define the duration of the timeout used for graceful shutdown
	private static final long TIMEOUT_DURATION = 10;

	// Define the timeunit of the duration
	private static final @NotNull TimeUnit TIMEOUT_DURATION_UNIT = TimeUnit.SECONDS;

	// Display name of the scheduler pool
	private final @NotNull String displayName;

	// Define the executor server for a scheduler pool
	private final @NotNull ScheduledExecutorService pool;


	/**
	 * Create a scheduler pool
	 *
	 * @param name the display name of the scheduler pool
	 * @param threadCount the number of threads in the scheduler pool
	 */
	public SchedulerPool(@NotNull String name, int threadCount) {
		// Set the display name of the scheduler pool
		displayName = name;

		// Create a scheduler pool for the defined number of threads
		pool = Executors.newScheduledThreadPool(threadCount);
	}


	/**
	 * Submit a runnable task to the scheduler pool
	 * <p></p>
	 * Uses default period of {@value TIMEOUT_DURATION} seconds
	 *
	 * @param task the task to execute
	 * @return boolean for if the task was submitted to the scheduler pool
	 */
	public boolean schedule(@NotNull Runnable task) {
		// Schedule the task using default time values
		return schedule(task, TIMEOUT_DURATION, TIMEOUT_DURATION_UNIT);
	}


	/**
	 * Submit a runnable task to the scheduler pool
	 *
	 * @param task the task to execute
	 * @param period how often the scheduler should run
	 * @param periodTimeunit the timeunit of the period
	 * @return boolean for if the task was submitted to the scheduler pool
	 */
	public boolean schedule(@NotNull Runnable task, long period, @NotNull TimeUnit periodTimeunit) {
		try {
			// Submit the runnable task to the scheduler pool for execution
			pool.scheduleAtFixedRate(task, period, period, periodTimeunit);

			// Return that the task was submitted to the scheduler pool
			// NOTE: Returning `true` does not mean that the task has finished execution
			return true;
		} catch (RejectedExecutionException _) {
			logger.error("[{}] Unable to execute the task as it was rejected", displayName);
		} catch (NullPointerException _) {
			logger.error("[{}] Unable to execute the task as the task is null", displayName);
		} catch (Exception e) {
			logger.error("[{}] Unable to execute the task", displayName, e);
		}

		// Default to task execution failure
		return false;
	}


	/**
	 * Shutdown the scheduler pool gracefully or forcefully if graceful shutdown timeout elapses
	 *
	 * @return boolean for if the scheduler pool has been shut down
	 */
	public boolean shutdown() {
		try {
			// Log that the scheduler pool is being shutdown
			logger.trace("[{}] Shutting down the scheduler pool", displayName);

			// Shutdown the scheduler pool
			pool.shutdown();

			// Wait for submitted tasks to finish executing
			boolean finished = pool.awaitTermination(TIMEOUT_DURATION, TIMEOUT_DURATION_UNIT);

			// If all tasks finished execution before the timeout duration elapsed
			if (finished) {
				// Return that the scheduler pool has been shut down
				logger.trace("[{}] The scheduler pool has been gracefully shut down", displayName);
				return true;
			}

			// If the timeout duration elapsed before tasks could finish execution
			logger.error("[{}] Submitted tasks did not finish before timeout elapsed, forcing close", displayName);

			// Forcefully shutdown the scheduler pool
			pool.shutdownNow();

			// Return that the scheduler pool has been shut down
			logger.error("[{}] The scheduler pool has been forcefully shut down", displayName);
			return true;
		} catch (InterruptedException ie) {
			logger.error("Waiting for submitted tasks to finish executing was interrupted");
			Thread.currentThread().interrupt();
		}

		// Default to failed shutdown
		return false;
	}
}