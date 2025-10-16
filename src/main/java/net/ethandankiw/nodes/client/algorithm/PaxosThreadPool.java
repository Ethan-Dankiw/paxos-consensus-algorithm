package net.ethandankiw.nodes.client.algorithm;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SuppressWarnings("ClassCanBeRecord")
public class PaxosThreadPool {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(PaxosThreadPool.class);

	// Thread pool for the PAXOS algorithm
	private final @NotNull ExecutorService threadPool;


	/**
	 * Public Constructor
	 */
	public PaxosThreadPool(int threadCount) {
		threadPool = Executors.newFixedThreadPool(threadCount);
	}


	/**
	 * Execute a method in the thread pool
	 */
	public void execute(@NotNull Runnable task) {
		try {
			threadPool.execute(task);
		} catch (RejectedExecutionException ree) {
			logger.error("Task was rejected from the PAXOS thread pool: {}", ree.getMessage());
		} catch (NullPointerException npe) {
			logger.error("Task cannot be executed as it is null: {}", npe.getMessage());
		}
	}


	/**
	 * Shutdown the thread pool
	 */
	public boolean shutdown() {
		try {
			// Shutdown the thread pool
			threadPool.shutdown();

			// Return shutdown success
			return true;
		} catch (Exception e) {
			logger.error("Error occurred while shutting down thread pool");
		}

		// Default to shut down failure
		return false;
	}
}
