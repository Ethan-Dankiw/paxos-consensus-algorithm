package net.ethandankiw.data.records;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings("ClassWithoutLogger")
public record PaxosNetworkConfig(@NotNull List<ClientNetworkConfig> configs) {

	/**
	 * Find local network config
	 */
	public @Nullable ClientNetworkConfig getLocalConfig(@NotNull UUID uuid) {
		return configs().stream().filter((config) -> config.uuid().equals(uuid)).findFirst().orElse(null);
	}


	/**
	 * Find network config that is not the local client
	 */
	public @NotNull List<ClientNetworkConfig> getOtherConfigs(@NotNull UUID uuid) {
		// Create a list of configs
		List<ClientNetworkConfig> list = new ArrayList<>();

		// For each of the config values
		configs().forEach(config -> {
			// If the config uuid does not match the local uui
			if (!config.uuid().equals(uuid)) {
				list.add(config);
			}
		});

		// Return the list
		return list;
	}
}
