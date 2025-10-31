package nodes.server.nameserver;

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

class CloseServersideClientTest {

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


	private Method getCloseServerSideClientMethod() throws ClassNotFoundException, NoSuchMethodException {
		Method method = Class.forName("net.ethandankiw.nodes.server.NameServer")
							 .getDeclaredMethod("closeServersideClient", Socket.class);
		method.setAccessible(true);
		return method;
	}


	@Test
	void testCloseServersideClient_success() throws Exception {
		clientSocketUtilsMock.when(() -> ClientSocketUtils.closeConnection(any(Socket.class))).thenReturn(true);

		getCloseServerSideClientMethod().invoke(null, mock(Socket.class));

		// Assert that no error message was logged
		assertTrue(errContent.toString().isEmpty());
		// Verify the underlying utility was called
		clientSocketUtilsMock.verify(() -> ClientSocketUtils.closeConnection(any(Socket.class)));
	}


	@Test
	void testCloseServersideClient_failure() throws Exception {
		clientSocketUtilsMock.when(() -> ClientSocketUtils.closeConnection(any(Socket.class))).thenReturn(false);

		getCloseServerSideClientMethod().invoke(null, mock(Socket.class));

		assertTrue(errContent.toString().contains("Unable to close server-side client connection"));
	}
}