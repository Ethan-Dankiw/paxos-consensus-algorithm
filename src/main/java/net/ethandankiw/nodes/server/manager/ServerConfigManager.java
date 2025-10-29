package net.ethandankiw.nodes.server.manager;

import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.utils.UuidUtils;
import net.ethandankiw.data.records.connection.ConnectionInfo;
import net.ethandankiw.nodes.config.NetworkConfigParser;
import net.ethandankiw.nodes.config.ServerConfigParser;

public class ServerConfigManager {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(ServerConfigManager.class);

	// Store the Display Name of this server
	private final @NotNull String name;

	// Store the UUID of this server
	private final @NotNull UUID uuid;

	// Store the network config
	private final @NotNull List<ConnectionInfo> networkConnectionInfo;

	// Store the server config
	private final @NotNull ConnectionInfo serverConnectionInfo;


	/**
	 * Public Constructor
	 */
	public ServerConfigManager() throws IllegalStateException {
		// Log that the config manager is being created
		logger.trace("ServerConfigManager is being created...");

		// Set the display name of the server
		this.name = "NameServer";

		// Generate a unique identifier for the server
		this.uuid = UuidUtils.generate();

		// Create a server config parser
		ServerConfigParser serverConfigParser = new ServerConfigParser();

		// Parse the server's connection info from disk
		ConnectionInfo serverInfo = serverConfigParser.parseConnectionInfo();

		// If the server's connection info could not be parsed
		if (serverInfo == null) {
			logger.error("[{}] Server config could not be parsed", name);
			throw new IllegalStateException("Failed to parse server config");
		}

		// Store the server's connection info
		this.serverConnectionInfo = serverInfo;

		// Create a network config parser
		NetworkConfigParser networkConfigParser = new NetworkConfigParser();

		// Parse the list of connection info for the client network nodes
		List<ConnectionInfo> networkInfo = networkConfigParser.parseNetworkInfo();

		// If the network information could not be parsed
		if (networkInfo == null) {
			logger.error("[{}] Network config could not be parsed", name);
			throw new IllegalStateException("Failed to parse network config");
		}

		// Store the network's connection info
		this.networkConnectionInfo = networkInfo;
	}


	/**
	 * Get the name of the server
	 *
	 * @return the name of the server
	 */
	public @NotNull String getName() {
		return name;
	}


	/**
	 * Get the unique identifier for the server
	 *
	 * @return the unique identifier for the server
	 */
	public @NotNull UUID getServerUuid() {
		return uuid;
	}


	/**
	 * Get the available number of nodes in the network
	 *
	 * @return the number of nodes in the network
	 */
	public @NotNull Integer getNetworkSize() {
		return networkConnectionInfo.size();
	}


	/**
	 * Get the connection info for the server
	 *
	 * @return connection info for the server
	 */
	public @NotNull ConnectionInfo getServerConnectionInfo() {
		return serverConnectionInfo;
	}


	/**
	 * Get the connection info for the network
	 *
	 * @return connection info for the network
	 */
	public @NotNull List<ConnectionInfo> getNetworkConnectionInfo() {
		return networkConnectionInfo;
	}
}