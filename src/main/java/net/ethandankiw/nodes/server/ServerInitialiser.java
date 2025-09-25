package net.ethandankiw.nodes.server;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.crypto.KeyManager;

public class ServerInitialiser {

	public static final Logger logger = LoggerFactory.getLogger(ServerInitialiser.class);


	private ServerInitialiser() {
	}


	/**
	 * Initialise the KeyManager for public and private RSA keys, as well as the ConfigParser with the config directory
	 */
	public static boolean init() {
		// Log that keys are being generated
		logger.debug("Generating RSA keys...");

		// Generate RSA keys
		boolean generated = KeyManager.generateKeys();

		// If the keys could not be generated
		if (!generated) {
			logger.error("Unable to generate RSA keys for the NameServer");
			return false;
		}

		// Initialise the server and network configs
		boolean initialisedConfig = ServerConfigManager.init();

		// If the config files could not be initialised
		if (!initialisedConfig) {
			logger.error("Unable to initialise the configuration files for the NameServer and the network");
			return false;
		}

		// Initialise the server socket connection information using the server config
		boolean initialisedSocket = ServerSocketManager.init();

		// If the server socket could not be initialised with its connection information
		if (!initialisedSocket) {
			logger.error("Unable to initialise the server with socket connection information from the server config");
			return false;
		}

		// If keys can be generated, and the config parser has initialised
		return true;
	}

}
