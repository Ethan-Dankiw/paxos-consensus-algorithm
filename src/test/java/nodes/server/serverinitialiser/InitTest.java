package nodes.server.serverinitialiser;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import net.ethandankiw.core.crypto.KeyManager;
import net.ethandankiw.nodes.server.ServerConfigManagerOld;
import net.ethandankiw.nodes.server.ServerInitialiser;
import net.ethandankiw.nodes.server.ServerSocketManager;

class InitTest {

	// Tests successful initialization.
	@Test
	void testInitSuccess() {
		try (MockedStatic<KeyManager> keyManager = Mockito.mockStatic(KeyManager.class);
				MockedStatic<ServerConfigManagerOld> configManager = Mockito.mockStatic(ServerConfigManagerOld.class);
				MockedStatic<ServerSocketManager> socketManager = Mockito.mockStatic(ServerSocketManager.class)) {

			keyManager.when(KeyManager::generateKeys).thenReturn(true);
			configManager.when(ServerConfigManagerOld::init).thenReturn(true);
			socketManager.when(ServerSocketManager::init).thenReturn(true);

			boolean result = ServerInitialiser.init();
			Assertions.assertTrue(result);
		}
	}


	// Tests initialization failure due to publicKey generation failure.
	@Test
	void testInitKeyGenerationFailure() {
		try (MockedStatic<KeyManager> keyManager = Mockito.mockStatic(KeyManager.class)) {
			keyManager.when(KeyManager::generateKeys).thenReturn(false);
			boolean result = ServerInitialiser.init();
			Assertions.assertFalse(result);
		}
	}
}