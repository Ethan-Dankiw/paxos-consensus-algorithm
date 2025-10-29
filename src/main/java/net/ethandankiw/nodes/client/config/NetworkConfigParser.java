package net.ethandankiw.nodes.client.config;

import java.security.PublicKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.crypto.KeyManager;
import net.ethandankiw.core.parser.json.JsonParser;
import net.ethandankiw.core.utils.IntegerUtils;
import net.ethandankiw.core.utils.UuidUtils;
import net.ethandankiw.data.records.client.ClientNetworkConfig;

public class NetworkConfigParser {

	public static final Logger logger = LoggerFactory.getLogger(NetworkConfigParser.class);


	private NetworkConfigParser() {
	}


	/**
	 * Parses the raw decrypted JSON array string containing network configuration data into a list of
	 * ClientNetworkConfig records.
	 *
	 * @param rawConfigString The decrypted JSON array string containing network config maps.
	 * @return A list of ClientNetworkConfig records, or null if parsing/validation fails.
	 */
	public static @Nullable List<ClientNetworkConfig> parseNetworkConfig(@NotNull String rawConfigString) {
		// Create a JSON parser
		JsonParser parser = new JsonParser();

		// Parse the payload into a JSON object
		Object parsedJson = parser.parse(rawConfigString);

		// If the string could not be parsed
		if (!(parsedJson instanceof List<?> payloadJson)) {
			logger.error("Parsed JSON message does not contain a list");
			return null;
		}

		// Cast the parsed json to a list of network config maps
		@SuppressWarnings("unchecked") List<Map<String, String>> rawConfigs = (List<Map<String, String>>) payloadJson;

		// Create a list of ClientNetworkConfig
		List<ClientNetworkConfig> configs = new ArrayList<>();

		// For each of the configs
		for (Map<String, String> config : rawConfigs) {
			// Get the uuid, host, port and public key from the config
			UUID uuid = UuidUtils.generateFrom(config.get("uuid"));
			String name = config.get("name");
			String host = config.get("host");
			Integer port = IntegerUtils.fromString(config.get("port"));
			PublicKey publicKey = KeyManager.parsePublicKeyString(config.get("public_key"));

			// If the public key does not exist
			if (publicKey == null) {
				logger.error("Could not parse public key");
				return null;
			}

			// Append a new client network config object
			assert port != null;
			assert uuid != null;
			configs.add(new ClientNetworkConfig(uuid, name, host, port, publicKey));
		}

		// Return the list of configs
		return configs;
	}
}