package nodes.client.councilmember;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mockStatic;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import net.ethandankiw.core.socket.ClientSocketUtils;

class CreateServerConnectionTest {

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
	void testCreateServerConnection_invalidHost() throws Exception {
		Method method = Class.forName("net.ethandankiw.nodes.client.CouncilMember")
							 .getDeclaredMethod("createServerConnection", String.class, Integer.class);
		method.setAccessible(true);
		Object result = method.invoke(null, null, 1234);

		assertNull(result);
		assertTrue(errContent.toString()
							 .contains("Cannot create connection to the server as there is no associated host"));
	}


	@Test
	void testCreateServerConnection_invalidPort() throws Exception {
		Method method = Class.forName("net.ethandankiw.nodes.client.CouncilMember")
							 .getDeclaredMethod("createServerConnection", String.class, Integer.class);
		method.setAccessible(true);
		Object result = method.invoke(null, "localhost", null);

		assertNull(result);
		assertTrue(errContent.toString()
							 .contains("Cannot create connection to the server as there is no associated port"));
	}
}