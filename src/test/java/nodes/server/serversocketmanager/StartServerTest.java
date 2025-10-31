package nodes.server.serversocketmanager;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockStatic;

import java.net.ServerSocket;
import java.util.AbstractMap;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import net.ethandankiw.core.socket.ServerSocketUtils;
import net.ethandankiw.nodes.server.ServerConfigManagerOld;
import net.ethandankiw.nodes.server.ServerSocketManager;

class StartServerTest {

	private MockedStatic<ServerConfigManagerOld> serverConfigManagerMock;
	private MockedStatic<ServerSocketUtils> serverSocketUtilsMock;


	@BeforeEach
	void setUp() {
		serverConfigManagerMock = mockStatic(ServerConfigManagerOld.class, Mockito.withSettings()
																				  .defaultAnswer(Mockito.CALLS_REAL_METHODS));
		serverSocketUtilsMock = mockStatic(ServerSocketUtils.class, Mockito.withSettings()
																		   .defaultAnswer(Mockito.CALLS_REAL_METHODS));
	}


	@AfterEach
	void tearDown() {
		if (serverConfigManagerMock != null && !serverConfigManagerMock.isClosed()) {
			serverConfigManagerMock.close();
		}
		if (serverSocketUtilsMock != null && !serverSocketUtilsMock.isClosed()) {
			serverSocketUtilsMock.close();
		}
	}


	@Test
	void testStartServer_success() {
		// Arrange
		Map.Entry<String, Integer> connectionInfo = new AbstractMap.SimpleEntry<>("localhost", 8080);
		serverConfigManagerMock.when(() -> ServerConfigManagerOld.getServerConnectionInfo("connection"))
							   .thenReturn(connectionInfo);

		// Init
		boolean initialised = ServerSocketManager.init();
		assertTrue(initialised);

		// Act
		ServerSocket serverSocket = ServerSocketManager.startServer();

		// Assert
		assertNotNull(serverSocket);
	}


	@Test
	void testStartServer_socketCreationFails() {
		// Arrange
		Map.Entry<String, Integer> connectionInfo = new AbstractMap.SimpleEntry<>("localhost", 8080);
		serverConfigManagerMock.when(() -> ServerConfigManagerOld.getServerConnectionInfo("connection"))
							   .thenReturn(connectionInfo);
		serverSocketUtilsMock.when(() -> ServerSocketUtils.createSocket(anyString(), anyInt())).thenReturn(null);

		// Act
		ServerSocket serverSocket = ServerSocketManager.startServer();

		// Assert
		assertNull(serverSocket);
	}
}