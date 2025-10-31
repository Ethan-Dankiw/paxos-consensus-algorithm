package net.ethandankiw.nodes.client.threads;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.utils.UuidUtils;
import net.ethandankiw.nodes.client.CouncilMember;
import net.ethandankiw.nodes.client.paxos.PaxosAlgorithm;

public class ClientCommandThread {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(ClientCommandThread.class);

	// Flag to control the reading from the terminal
	private static final @NotNull AtomicBoolean isRunning = new AtomicBoolean(true);


	/**
	 * Private Constructor
	 */
	private ClientCommandThread() {
	}


	/**
	 * Start listening for a command from the terminal
	 */
	public static void startListening() {
		// Get the current UUID of the client
		UUID clientUUID = CouncilMember.configManager.getNetworkUuid();

		// If the client UUID does not exist
		if (clientUUID == null) {
			logger.error("Client does not have a UUID");
			return;
		}

		// Create an input stream reader for the terminal stdin
		InputStreamReader reader = new InputStreamReader(System.in);

		// Get a buffered reader
		BufferedReader in = new BufferedReader(reader);

		// Forever, read lines from the terminal
		while (isRunning.get()) {
			try {
				// If there is no data to be read
				if (!in.ready()) {
					//noinspection BusyWait
					Thread.sleep(100);
				}

				// Read a line from the terminal
				String line = in.readLine();

				// If the line does not exist
				if (line == null) {
					logger.error("Read in line does not exist");
					break;
				}

				// If the line is a STOP command
				if (line.trim().toLowerCase().startsWith("stop")) {
					logger.info("Received stop command from the user");
					break;
				}

				// If the lien is not an ELECT command
				if (!line.trim().toLowerCase().startsWith("elect")) {
					logger.warn("Received unknown command from the user");
					continue;
				}

				// Split the line based on equals sign
				String[] args = line.split("=", 2);

				// Get the UUID string from the second command
				String possibleUuid = args[1];

				// If the UUID is invalid
				if (!UuidUtils.verify(possibleUuid)) {
					logger.warn("Provided UUID is not in a valid V4 format");
					continue;
				}

				// Parse the UUID into a UUID object
				UUID uuid = UuidUtils.generateFrom(possibleUuid);

				// If the UUID could not be parsed
				if (uuid == null) {
					logger.warn("Provided UUID could not be parsed");
					continue;
				}

				// Log that an elect message is being sent
				logger.info("Electing {}", uuid);

				// Elect the current client
				PaxosAlgorithm.startElection(uuid);
			} catch (IOException ioe) {
				logger.error("Unable to read line from the terminal due to an IOException: {}", ioe.getMessage());
			} catch (InterruptedException e) {
				logger.error("Unable to read line from the terminal due to an InterruptedException: {}", e.getMessage());
			}
		}

		try {
			// Close the input stream and buffered reader
			reader.close();
			in.close();
		} catch (IOException _) {
			logger.error("Unable to close the input stream and buffered reader");
		}
	}


	/**
	 * Shutdown the command thread
	 */
	public static void shutdown() {
		isRunning.set(false);
	}
}
