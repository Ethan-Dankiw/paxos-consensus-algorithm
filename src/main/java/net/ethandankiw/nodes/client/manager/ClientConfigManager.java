package net.ethandankiw.nodes.client.manager;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.enums.NetworkProfile;
import net.ethandankiw.data.records.client.ClientNetworkConfig;
import net.ethandankiw.data.records.connection.ConnectionInfo;
import net.ethandankiw.nodes.config.ServerConfigParser;

public class ClientConfigManager {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(ClientConfigManager.class);

	// Store the server config
	private final @NotNull ConnectionInfo serverConnectionInfo;

	// Store the Display Name of this client
	private @NotNull String name = "CouncilMember";

	// Store the Network Profile of this client
	private @NotNull NetworkProfile profile = NetworkProfile.RELIABLE;

	// Store the UUID of this client
	private @Nullable UUID networkUuid;

	// Store the network config
	private @Nullable List<ClientNetworkConfig> networkConnectionInfo;

	// Latch to wait for network config to be received
	private final @NotNull CountDownLatch configLatch = new CountDownLatch(1);


	/**
	 * Public Constructor
	 */
	public ClientConfigManager() throws IllegalStateException {
		// Log that the config manager is being created
		logger.trace("ClientConfigManager is being created...");

		// Create a server config parser
		ServerConfigParser serverConfigParser = new ServerConfigParser();

		// Parse the server's connection info from disk
		ConnectionInfo serverInfo = serverConfigParser.parseConnectionInfo();

		// If the server's connection info could not be parsed
		if (serverInfo == null) {
			logger.error("Server config could not be parsed");
			throw new IllegalStateException("Failed to parse server config");
		}

		// Store the server's connection info
		this.serverConnectionInfo = serverInfo;
	}

	/**
	 * Set the network config for the client
	 */
	public void setNetworkConfig(@Nullable List<ClientNetworkConfig> config) {
		this.networkConnectionInfo = config;

		// Countdown the latch when a valid config is received
		if (config != null && !config.isEmpty()) {
			configLatch.countDown();
		}
	}

	/**
	 * Wait for the network config to be received
	 */
	public void awaitNetworkConfig() {
		try {
			configLatch.await();
		} catch (InterruptedException _) {
			logger.warn("Waiting for network config was interrupted");
			Thread.currentThread().interrupt();
		}
	}


	/**
	 * Set the name of the client
	 */
	public void setName(@NotNull String name) {
		this.name = name;
	}


	/**
	 * Set the network UUID of the client
	 */
	public void setNetworkUuid(@NotNull UUID uuid) {
		this.networkUuid = uuid;
	}


	/**
	 * Get the UUID of the client
	 */
	public @Nullable UUID getNetworkUuid() {
		return networkUuid;
	}


	/**
	 * Set the network profile of the client
	 */
	public void setNetworkProfile(@NotNull NetworkProfile profile) {
		this.profile = profile;
	}


	/**
	 * Get the network profile for the client
	 */
	public @NotNull NetworkProfile getNetworkProfile() {
		return profile;
	}


	/**
	 * Get the connection info for the server
	 */
	public @NotNull ConnectionInfo getServerConnectionInfo() {
		return serverConnectionInfo;
	}

	/**
	 * Get the network config
	 */
	public @Nullable List<ClientNetworkConfig> getNetworkConfigs() {
		return networkConnectionInfo;
	}

}