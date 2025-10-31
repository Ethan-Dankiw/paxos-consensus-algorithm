package nodes.client.councilmember;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.net.Socket;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import net.ethandankiw.core.socket.ClientSocketUtils;

class CloseServerConnectionTest {

	private final ByteArrayOutputStream errContent = new ByteArrayOutputStream();
	private final PrintStream originalErr = System.err;
	private MockedStatic<ClientSocketUtils> clientSocketUtilsMock;


	@BeforeEach
	void setUp() {
		System.setErr(new PrintStream(errContent));
		clientSocketUtilsMock = mockStatic(ClientSocketUtils.class);
	}


	@AfterEach
	void tearDown() {
		System.setErr(originalErr);
		clientSocketUtilsMock.close();
	}


	@Test
	void testCloseServerConnection_failure() throws Exception {
		clientSocketUtilsMock.when(() -> ClientSocketUtils.closeConnection(any(Socket.class))).thenReturn(false);
		Method method = Class.forName("net.ethandankiw.nodes.client.CouncilMember")
							 .getDeclaredMethod("closeServerConnection", Socket.class);
		method.setAccessible(true);
		method.invoke(null, mock(Socket.class));

		assertTrue(errContent.toString().contains("Unable to close client socket"));
	}
}