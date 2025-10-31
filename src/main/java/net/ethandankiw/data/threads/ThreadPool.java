package net.ethandankiw.data.threads;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ThreadPool {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(ThreadPool.class);

	// Define the duration of the timeout used for graceful shutdown
	// 1 second is used since messages are quick on a local machine
	// The primary motivation for the short duration is because reading from a socket is a blocking operation
	// 	that will almost always prevent a graceful shutdown since the socket is active
	private static final long TIMEOUT_DURATION = 1;

	// Define the timeunit of the duration
	private static final @NotNull TimeUnit TIMEOUT_DURATION_UNIT = TimeUnit.SECONDS;

	// Define the executor server for a thread pool
	private final @NotNull ExecutorService pool;


	/**
	 * Create a thread pool
	 *
	 * @param name the display name of the thread pool
	 * @param threadCount the number of threads in the thread pool
	 */
	public ThreadPool(@NotNull String name, int threadCount) {
		// Create a thread pool factory
		ThreadFactory namedThreadFactory = new ThreadFactory() {

			private final AtomicInteger threadCount = new AtomicInteger(0);
			private final String poolName = name;


			@Override
			public Thread newThread(@NotNull Runnable task) {
				Thread thread = new Thread(task, poolName + "-" + threadCount.getAndIncrement());
				//				thread.setDaemon(true);
				return thread;
			}
		};

		// Create a thread pool for the defined number of threads
		pool = Executors.newFixedThreadPool(threadCount, namedThreadFactory);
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
			logger.error("Unable to execute the task as it was rejected");
		} catch (NullPointerException npe) {
			logger.error("Unable to execute the task as the task is null");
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
			logger.trace("Shutting down the thread pool");

			// Shutdown the thread pool
			pool.shutdown();

			// Wait for submitted tasks to finish executing
			boolean finished = pool.awaitTermination(TIMEOUT_DURATION, TIMEOUT_DURATION_UNIT);

			// If all tasks finished execution before the timeout duration elapsed
			if (finished) {
				// Return that the thread pool has been shut down
				logger.trace("The thread pool has been gracefully shut down");
				return true;
			}

			// If the timeout duration elapsed before tasks could finish execution
			logger.error("Submitted tasks did not finish before timeout elapsed, forcing close");

			// Forcefully shutdown the thread pool
			pool.shutdownNow();

			// Return that the thread pool has been shut down
			logger.error("The thread pool has been forcefully shut down");
			return true;
		} catch (InterruptedException ie) {
			logger.error("Waiting for submitted tasks to finish executing was interrupted");
			Thread.currentThread().interrupt();
		}

		// Default to failed shutdown
		return false;
	}
}