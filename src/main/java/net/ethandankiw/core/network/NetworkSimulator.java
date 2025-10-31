package net.ethandankiw.core.network;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.enums.NetworkProfile;
import net.ethandankiw.nodes.client.CouncilMember;

/**
 * Utility class to simulate network latency and failure based on a client's NetworkProfile.
 */
public class NetworkSimulator {

	public static final Logger logger = LoggerFactory.getLogger(NetworkSimulator.class);

	// Static Random instance for non-cryptographic random numbers
	private static final Random RANDOM = ThreadLocalRandom.current();


	private NetworkSimulator() {
	}


	/**
	 * Apply network simulation logic (latency or failure) based on the client's profile.
	 * This method should be called before processing or sending a message.
	 *
	 * @return true if the operation should proceed, false if a failure (crash) is simulated.
	 */
	public static boolean applySimulationDelay() {
		// Get the current runtime profile of this council member
		NetworkProfile profile = CouncilMember.configManager.getNetworkProfile();

		// Always proceed if the profile is null (shouldn't happen in configured systems)
		if (profile == null) {
			return true;
		}

		return switch (profile) {
			case RELIABLE -> {
				// Minimal delay to simulate quick local processing (10ms)
				simulateDelay(10);
				yield true;
			}
			case STANDARD -> {
				// Moderate, variable delay (e.g., 50ms to 250ms)
				long delay = 50L + RANDOM.nextInt(200);
				simulateDelay(delay);
				yield true;
			}
			case LATENT -> {
				// Significant, variable delay (e.g., 500ms to 2000ms)
				long delay = 500L + RANDOM.nextInt(1500);
				simulateDelay(delay);
				yield true;
			}
			case FAILURE -> {
				// 5% chance of crash/permanent unresponsiveness (simulated by returning false)
				if (RANDOM.nextDouble() < 0.05) {
					logger.error("Simulating CRASH/FAILURE. Aborting operation.");
					// Returning false stops the calling Paxos thread from sending a response.
					yield false;
				}
				// 10% chance of extreme delay (e.g., 500ms to 5000ms)
				if (RANDOM.nextDouble() < 0.1) {
					long delay = 500L + RANDOM.nextInt(4500);
					simulateDelay(delay);
				}
				yield true;
			}
		};
	}

	/**
	 * Helper method to wrap Thread.sleep in a try-catch block.
	 */
	private static void simulateDelay(long millis) {
		if (millis > 0) {
			logger.trace("Simulating delay of {}ms...", millis);
			try {
				Thread.sleep(millis);
			} catch (InterruptedException e) {
				logger.warn("Simulation delay interrupted.");
				Thread.currentThread().interrupt();
			}
		}
	}
}