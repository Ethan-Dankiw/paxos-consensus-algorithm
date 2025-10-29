package net.ethandankiw.data.threads;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BidirectionalLatch {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(BidirectionalLatch.class);

	// Default a lock that enables safe re-locking by the same thread
	private final @NotNull ReentrantLock lock = new ReentrantLock();

	// Define a condition variable that allows for a thread to wait until the counter reaches zero
	private final @NotNull Condition condition = lock.newCondition();

	// Define an atomic integer that allows for counting up and down
	private final @NotNull AtomicInteger counter;


	/**
	 * Public Constructor
	 */
	public BidirectionalLatch(@NotNull Integer initialValue) {
		// Define the counter used for the latch
		counter = new AtomicInteger(initialValue);
	}


	/**
	 * Decrement the latch value by 1
	 */
	public void countDown() {
		// Perform the countdown task
		performTask(() -> {
			// Decrement the counter
			int count = counter.decrementAndGet();

			// If the counter has reached zero
			if (count <= 0) {
				counter.set(0);
				condition.signalAll();
			}
		});
	}


	/**
	 * Increment the latch value by 1
	 */
	public void countUp() {
		// Perform the countup task
		// Increment the counter
		performTask(counter::incrementAndGet);
	}


	/**
	 * Get the current value of the latch
	 *
	 * @return the current value of the latch, or null if it could not be fetched
	 */
	public @Nullable Integer getCount() {
		// Store a nullable integer for the current value
		AtomicReference<@Nullable Integer> value = new AtomicReference<>(null);

		// Get the value from the counter
		performTask(() -> value.set(counter.get()));

		// Return the value of the counter
		return value.get();
	}


	/**
	 * Wait for the latch to reach 0
	 */
	public void await() {
		// Perform the await task
		performTask(() -> {
			// While the counter is greater than zero
			while (counter.get() > 0) {
				try {
					condition.await();
				} catch (InterruptedException e) {
					logger.error("Interrupted while waiting for latch");
					Thread.currentThread().interrupt();
				}
			}
		});
	}


	/**
	 * Helper function that acquires the lock, performs a task and releases the lock
	 *
	 * @param task the task to perform
	 */
	private void performTask(@NotNull Runnable task) {
		// Acquire the lock
		lock.lock();

		try {
			// Perform the task
			task.run();
		} finally {
			// Release the lock
			lock.unlock();
		}
	}
}