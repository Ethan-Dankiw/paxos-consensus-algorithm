package nodes.server.serversocketmanager;

import net.ethandankiw.nodes.server.ServerConfigManagerOld;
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
		try (MockedStatic<ServerConfigManagerOld> configManager = Mockito.mockStatic(ServerConfigManagerOld.class)) {
			configManager.when(() -> ServerConfigManagerOld.getServerConnectionInfo("connection"))
					.thenReturn(Map.entry("localhost", 8080));
			boolean result = ServerSocketManager.init();
			Assertions.assertTrue(result);
		}
	}

	// Tests initialization failure due to missing connection information.
	@Test
	void testInitMissingConnectionInfo() {
		try (MockedStatic<ServerConfigManagerOld> configManager = Mockito.mockStatic(ServerConfigManagerOld.class)) {
			configManager.when(() -> ServerConfigManagerOld.getServerConnectionInfo("connection"))
					.thenReturn(null);
			boolean result = ServerSocketManager.init();
			Assertions.assertFalse(result);
		}
	}
}