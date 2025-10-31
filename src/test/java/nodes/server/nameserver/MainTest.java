package nodes.server.nameserver;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.net.ServerSocket;
import java.net.Socket;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import net.ethandankiw.core.socket.ServerSocketUtils;
import net.ethandankiw.nodes.server.NameServer;
import net.ethandankiw.nodes.server.ServerInitialiser;
import net.ethandankiw.nodes.server.ServerSocketManager;

class MainTest {

	private final ByteArrayOutputStream errContent = new ByteArrayOutputStream();
	private final PrintStream originalErr = System.err;
	private MockedStatic<ServerInitialiser> serverInitialiserMock;
	private MockedStatic<ServerSocketManager> serverSocketManagerMock;
	private MockedStatic<ServerSocketUtils> serverSocketUtilsMock;


	@BeforeEach
	void setUp() {
		System.setErr(new PrintStream(errContent));
		serverInitialiserMock = mockStatic(ServerInitialiser.class);
		serverSocketManagerMock = mockStatic(ServerSocketManager.class);
		serverSocketUtilsMock = mockStatic(ServerSocketUtils.class);
	}


	@AfterEach
	void tearDown() {
		System.setErr(originalErr);
		serverInitialiserMock.close();
		serverSocketManagerMock.close();
		serverSocketUtilsMock.close();
	}


	@Test
	void testMain_initialisationFails() {
		serverInitialiserMock.when(ServerInitialiser::init).thenReturn(false);
		NameServer.main(new String[] {});
		assertTrue(errContent.toString().contains("NameServer could not be initialised"));
	}


	@Test
	void testMain_serverStartFails() {
		serverInitialiserMock.when(ServerInitialiser::init).thenReturn(true);
		serverSocketManagerMock.when(ServerSocketManager::startServer).thenReturn(null);
		NameServer.main(new String[] {});
		assertTrue(errContent.toString().contains("Unable to start the server"));
	}


	@Test
	void testMain_acceptConnectionFails() {
		serverInitialiserMock.when(ServerInitialiser::init).thenReturn(true);
		serverSocketManagerMock.when(ServerSocketManager::startServer).thenReturn(mock(ServerSocket.class));
		serverSocketUtilsMock.when(() -> ServerSocketUtils.acceptConnection(any(ServerSocket.class))).thenReturn(null);
		NameServer.main(new String[] {});
		assertTrue(errContent.toString().contains("Unable to accept client connection"));
	}


	@Test
	void testMain_successfulConnection() {
		// This test ensures the main loop runs and correctly calls handleClient.
		// The detailed success logic for handleClient is in its own test class.
		serverInitialiserMock.when(ServerInitialiser::init).thenReturn(true);
		serverSocketManagerMock.when(ServerSocketManager::startServer).thenReturn(mock(ServerSocket.class));
		serverSocketUtilsMock.when(() -> ServerSocketUtils.acceptConnection(any(ServerSocket.class)))
							 .thenReturn(mock(Socket.class));

		// Stubbing static method of a different class to avoid NullPointerException inside handleClient
		try (MockedStatic<net.ethandankiw.core.socket.InputStreamUtils> inputStreamUtilsMock = mockStatic(net.ethandankiw.core.socket.InputStreamUtils.class)) {
			inputStreamUtilsMock.when(() -> net.ethandankiw.core.socket.InputStreamUtils.getInputStream(any(Socket.class)))
								.thenReturn(null);
			NameServer.main(new String[] {});
		}
		// No error indicates the main loop is working.
		assertTrue(errContent.toString().contains("Unable to retrieve public key from the client"));
	}
}