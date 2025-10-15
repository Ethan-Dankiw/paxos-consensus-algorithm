package net.ethandankiw.data.records;

import java.net.Socket;
import java.util.List;

import org.jetbrains.annotations.NotNull;

/**
 * Store the client network configuration details
 *
 * @param uuid the UUID of the client
 * @param socket the Socket of the client
 * @param host the host address of the client
 * @param port the port number the client is listening on
 * @param publicKey the public key of the client
 */
@SuppressWarnings("ClassWithoutLogger")
public record ClientNetworkConfig(@NotNull String uuid, @NotNull Socket socket, @NotNull String host, int port,
								  @NotNull String publicKey) {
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

		// Add the UUID
		builder.append(String.format(format, "uuid", this.uuid)).append(",");

		// Add the host
		builder.append(String.format(format, "host", this.host)).append(",");

		// Add the port
		builder.append(String.format(format, "port", this.port)).append(",");

		// Add the public key
		builder.append(String.format(format, "public_key", this.publicKey));

		// Add the closing brace
		builder.append("}");

		// Return the stringified config
		return builder.toString();
	}

	/**
	 * Stringify a list of client network configurations as a JSON array string:
	 * "[{"uuid":...}, {"uuid":...}, ...]"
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
}
