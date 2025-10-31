package net.ethandankiw.nodes.server.store;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.ReentrantLock;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.data.records.client.ClientConnection;

public class ServerRegistryStore {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(ServerRegistryStore.class);

	// Flag that indicates if the registry has changed
	private static final AtomicBoolean isDirty = new AtomicBoolean(false);

	// Create a mutex for the registry
	private static final ReentrantLock lock = new ReentrantLock();

	// Thread-safe map to store persistent client connections
	private static final List<ClientConnection> registry = new ArrayList<>();


	/**
	 * Private Constructor
	 */
	private ServerRegistryStore() {
	}


	/**
	 * Add a client connection to the actively connected clients list
	 *
	 * @param client the client connection to add
	 * @return boolean for if the client connection was added
	 */
	public static boolean addClient(@NotNull ClientConnection client) {
		// Get the lock on the registry
		lock.lock();

		try {
			// Add the client to the connection client registry
			registry.add(client);

			// Mark the client registry as dirty
			markDirty();

			// Release the lock
			lock.unlock();

			// Return successful add to the registry
			return true;
		} catch (UnsupportedOperationException uop) {
			logger.error("Unable to add the client as the operation is not supported");
		} catch (ClassCastException cce) {
			logger.error("Unable to add the client as there was a casting exception");
		} catch (NullPointerException npe) {
			logger.error("Unable to add the client as it is null");
		} catch (IllegalArgumentException iae) {
			logger.error("Unable to add the client as some field prevents it from being added");
		}

		// Release the lock
		lock.unlock();

		// Return unsuccessful add to the registry
		return false;
	}


	/**
	 * Remove a client from the registry
	 *
	 * @return true if the client was removed, false if not
	 */
	public static boolean removeClient(@NotNull ClientConnection client) {
		// Get the lock on the registry
		lock.lock();

		try {
			// Remove the client from the registry
			registry.remove(client);

			// Mark the registry as dirty
			markDirty();

			// Release the lock
			lock.unlock();

			// Return that the remove was successful
			return true;
		} catch (UnsupportedOperationException uop) {
			logger.error("Unable to remove the client as the operation is not supported");
		} catch (ClassCastException cce) {
			logger.error("Unable to remove the client as there was a casting exception");
		} catch (NullPointerException npe) {
			logger.error("Unable to remove the client as it is null");
		}

		// Release the lock
		lock.unlock();

		// Return that the client was not removed
		return false;
	}


	/**
	 * Remove a list of clients from the registry
	 */
	public static void removeClients(@NotNull List<ClientConnection> clients) {
		// Get the lock on the registry
		lock.lock();

		// Create a list of all the UUIDs for the clients to remove
		List<UUID> toRemove = clients.stream().map(ClientConnection::uuid).toList();

		// Remove any clients that match the UUID of a client in the registry
		registry.removeIf(client -> toRemove.contains(client.uuid()));

		// Mark the registry as dirty
		markDirty();

		// Release the lock
		lock.unlock();
	}


	/**
	 * Mark the registry as dirty, signaling a configuration change.
	 */
	public static void markDirty() {
		isDirty.set(true);
	}


	/**
	 * Checks if the registry is dirty, and if so, clears the flag in a thread-safe manner.
	 *
	 * @return true if the flag was set (i.e., a config change occurred), false otherwise.
	 */
	public static boolean isDirty() {
		return isDirty.compareAndSet(true, false);
	}


	/**
	 * Get the list of connected clients from the registry
	 *
	 * @return list of connected clients
	 */
	public static @NotNull List<ClientConnection> getClients() {
		return registry;
	}
}