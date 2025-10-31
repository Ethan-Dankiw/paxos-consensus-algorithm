package nodes.server.serversocketmanager;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.net.ServerSocket;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import net.ethandankiw.core.socket.ServerSocketUtils;
import net.ethandankiw.nodes.server.ServerSocketManager;

class CloseServerTest {

	private final ByteArrayOutputStream errContent = new ByteArrayOutputStream();
	private final PrintStream originalErr = System.err;

	private MockedStatic<ServerSocketUtils> serverSocketUtilsMock;


	@BeforeEach
	void setUp() {
		System.setErr(new PrintStream(errContent));
		serverSocketUtilsMock = mockStatic(ServerSocketUtils.class);
	}


	@AfterEach
	void tearDown() {
		System.setErr(originalErr);
		serverSocketUtilsMock.close();
	}


	@Test
	void testCloseServer_success() {
		// Arrange
		ServerSocket mockSocket = mock(ServerSocket.class);
		serverSocketUtilsMock.when(() -> ServerSocketUtils.closeConnection(any(ServerSocket.class))).thenReturn(true);

		// Act
		ServerSocketManager.closeServer(mockSocket);

		// Assert
		serverSocketUtilsMock.verify(() -> ServerSocketUtils.closeConnection(mockSocket), times(1));
		assertTrue(errContent.toString().isEmpty());
	}


	@Test
	void testCloseServer_failure() {
		// Arrange
		ServerSocket mockSocket = mock(ServerSocket.class);
		serverSocketUtilsMock.when(() -> ServerSocketUtils.closeConnection(any(ServerSocket.class))).thenReturn(false);

		// Act
		ServerSocketManager.closeServer(mockSocket);

		// Assert
		serverSocketUtilsMock.verify(() -> ServerSocketUtils.closeConnection(mockSocket), times(1));
		assertTrue(errContent.toString().contains("Unable to close server socket"));
	}
}