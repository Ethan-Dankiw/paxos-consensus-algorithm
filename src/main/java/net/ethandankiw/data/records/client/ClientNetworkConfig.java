package net.ethandankiw.data.records.client;

import java.security.PublicKey;
import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;

import net.ethandankiw.core.crypto.KeyManager;

/**
 * Store the client network configuration details
 *
 * @param uuid the UUID of the client
 * @param name the display name of the client
 * @param host the host address of the client
 * @param port the port number the client is listening on
 * @param publicKey the public key of the client
 */
@SuppressWarnings("ClassWithoutLogger")
public record ClientNetworkConfig(@NotNull UUID uuid, @NotNull String name, @NotNull String host, int port,
								  @NotNull PublicKey publicKey) {

	/**
	 * Stringify a list of client network configurations as a JSON array string: "[{"uuid":...}, {"uuid":...}, ...]"
	 *
	 * @param configs the list of client network configurations to stringify
	 * @return the stringified list of client network configurations
	 */
	public static @NotNull String stringifyList(@NotNull List<ClientNetworkConfig> configs) {
		// Convert each config to its stringified form and join them with commas, wrapped in array brackets.
		return configs.stream()
					  .map(ClientNetworkConfig::stringify)
					  .reduce("[", (a, b) -> a.equals("[") ? a + b : a + ", " + b)
					  .concat("]");
	}


	/**
	 * Stringify the client network config as "{"uuid":uuid,"host":host,"port":port,"publicKey":publicKey}"
	 *
	 * @return the stringified client network config
	 */
	@SuppressWarnings("StringBufferReplaceableByString")
	public @NotNull String stringify() {
		// Create a string builder
		StringBuilder builder = new StringBuilder();

		// Add the opening brace
		builder.append("{");

		// Constant format for string replacement
		String format = "\"%s\":\"%s\"";

		// Add the UUID of the client
		builder.append(String.format(format, "uuid", this.uuid)).append(",");

		// Add the name of the client
		builder.append(String.format(format, "name", this.name)).append(",");

		// Add the host for the client
		builder.append(String.format(format, "host", this.host)).append(",");

		// Add the port for the client
		builder.append(String.format(format, "port", this.port)).append(",");

		// Add the public key of the client
		String encodedKey = KeyManager.encodePublicKey(publicKey);
		builder.append(String.format(format, "public_key", encodedKey));

		// Add the closing brace
		builder.append("}");

		// Return the stringified config
		return builder.toString();
	}
}