package nodes.server.serversocketmanager;

import net.ethandankiw.nodes.server.ServerConfigManager;
import net.ethandankiw.nodes.server.ServerSocketManager;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Map;

class InitTest {
	// Tests successful initialization.
	@Test
	void testInitSuccess() {
		try (MockedStatic<ServerConfigManager> configManager = Mockito.mockStatic(ServerConfigManager.class)) {
			configManager.when(() -> ServerConfigManager.getServerConnectionInfo("connection"))
					.thenReturn(Map.entry("localhost", 8080));
			boolean result = ServerSocketManager.init();
			Assertions.assertTrue(result);
		}
	}

	// Tests initialization failure due to missing connection information.
	@Test
	void testInitMissingConnectionInfo() {
		try (MockedStatic<ServerConfigManager> configManager = Mockito.mockStatic(ServerConfigManager.class)) {
			configManager.when(() -> ServerConfigManager.getServerConnectionInfo("connection"))
					.thenReturn(null);
			boolean result = ServerSocketManager.init();
			Assertions.assertFalse(result);
		}
	}
}