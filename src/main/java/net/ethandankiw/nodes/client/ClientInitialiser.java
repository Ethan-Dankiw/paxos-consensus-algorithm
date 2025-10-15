package net.ethandankiw.nodes.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.crypto.KeyManager;
import net.ethandankiw.core.parser.config.ConfigParser;

public class ClientInitialiser {

	public static final Logger logger = LoggerFactory.getLogger(ClientInitialiser.class);


	private ClientInitialiser() {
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
			logger.error("Unable to generate RSA keys for the CouncilMember");
			return false;
		}

		// Initialise the client config manager
		boolean initialisedConfig = ClientConfigManager.init();

		// If the config files could not be initialised
		if (!initialisedConfig) {
			logger.error("Unable to initialise the configuration files for the CouncilMember and the network");
			return false;
		}

		// Return initialisation success
		return true;
	}
}
