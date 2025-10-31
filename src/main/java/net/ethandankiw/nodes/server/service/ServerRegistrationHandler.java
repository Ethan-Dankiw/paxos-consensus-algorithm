package net.ethandankiw.nodes.server.service;

import java.net.Socket;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.records.client.ClientConnection;
import net.ethandankiw.data.records.connection.ConnectionInfo;
import net.ethandankiw.nodes.handshake.ServerKeyHandshake;
import net.ethandankiw.nodes.server.NameServer;
import net.ethandankiw.nodes.server.store.ServerRegistryStore;

public class ServerRegistrationHandler {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(ServerRegistrationHandler.class);


	/**
	 * private Constructor
	 */
	private ServerRegistrationHandler() {
	}


	/**
	 * Handle a client registering its node to the server
	 *
	 * @param client the client that is attempting to register itself
	 * @return boolean for if the client was registered
	 */
	public static boolean handleClientRegister(@NotNull Socket client) {
		// Exchange keys with the client
		ClientConnection connection = ServerKeyHandshake.performHandshake(client);

		// If the handshake could not be established
		if (connection == null) {
			logger.error("Unable to perform public key handshake with client");
			return false;
		}

		// Allocate a unique unused host and port for the client
		ConnectionInfo allocatedConnection = NameServer.allocateConnectionInfo(connection.uuid());

		// If a connection could not be allocated
		if (allocatedConnection == null) {
			logger.error("Unable to allocate connection for client");
			return false;
		}

		// Add the client to the connection manager
		boolean added = ServerRegistryStore.addClient(connection);

		// If the client was not added
		if (!added) {
			logger.error("Client could not be registered");
			return false;
		}

		// Return successful registration
		return true;
	}
}