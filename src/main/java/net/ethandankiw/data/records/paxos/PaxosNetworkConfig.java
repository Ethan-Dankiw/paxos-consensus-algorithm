package net.ethandankiw.data.records.paxos;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.records.client.ClientNetworkConfig;
import net.ethandankiw.nodes.client.manager.ClientMessageManager;

@SuppressWarnings("ClassWithoutLogger")
public record PaxosNetworkConfig(@NotNull List<ClientNetworkConfig> configs) {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(PaxosNetworkConfig.class);

	/**
	 * Find the network config for any client by UUID.
	 */
	public @Nullable ClientNetworkConfig getConfigByUuid(@Nullable UUID uuid) {
		// If the uuid does not exist
		if (uuid == null) {
			return null;
		}

		// Attempt to find the config
		return configs.stream().filter(config -> config.uuid().equals(uuid)).findFirst().orElse(null);
	}


	/**
	 * Find network config that is not the local client
	 */
	public @NotNull List<ClientNetworkConfig> getOtherConfigs(@NotNull UUID uuid) {
		// Create a list of configs
		List<ClientNetworkConfig> list = new ArrayList<>();

		// For each of the config values
		configs.forEach(config -> {
			// If the config uuid does not match the local uui
			if (!config.uuid().equals(uuid)) {
				list.add(config);
			}
		});

		// Return the list
		return list;
	}
}