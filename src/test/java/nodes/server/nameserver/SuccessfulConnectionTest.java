package nodes.server.nameserver;

import net.ethandankiw.core.messaging.MessageFactory;
import net.ethandankiw.core.messaging.MessageVerifier;
import net.ethandankiw.core.socket.ClientSocketUtils;
import net.ethandankiw.core.socket.InputStreamUtils;
import net.ethandankiw.data.messages.PublicKeyMessage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.io.InputStream;
import java.lang.reflect.Method;
import java.net.Socket;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class SuccessfulConnectionTest {

	private MockedStatic<InputStreamUtils> inputStreamUtilsMock;
	private MockedStatic<MessageFactory> messageFactoryMock;
	private MockedStatic<MessageVerifier> messageVerifierMock;
	private MockedStatic<ClientSocketUtils> clientSocketUtilsMock;

	@BeforeEach
	void setUp() {
		inputStreamUtilsMock = mockStatic(InputStreamUtils.class);
		messageFactoryMock = mockStatic(MessageFactory.class);
		messageVerifierMock = mockStatic(MessageVerifier.class);
		clientSocketUtilsMock = mockStatic(ClientSocketUtils.class);
	}

	@AfterEach
	void tearDown() {
		inputStreamUtilsMock.close();
		messageFactoryMock.close();
		messageVerifierMock.close();
		clientSocketUtilsMock.close();
	}

	@Test
	void testHandleClient_successfulPath() throws Exception {
		// Arrange: Mock all dependencies to simulate a successful flow
		inputStreamUtilsMock.when(() -> InputStreamUtils.getInputStream(any(Socket.class))).thenReturn(mock(InputStream.class));
		inputStreamUtilsMock.when(() -> InputStreamUtils.readInputStream(any(InputStream.class))).thenReturn("valid message");
		messageFactoryMock.when(() -> MessageFactory.fromJson(anyString())).thenReturn(mock(PublicKeyMessage.class));
		messageVerifierMock.when(() -> MessageVerifier.verify(any(PublicKeyMessage.class))).thenReturn(true);
		clientSocketUtilsMock.when(() -> ClientSocketUtils.closeConnection(any(Socket.class))).thenReturn(true);

		// Act: Invoke the private handleClient method
		Method method = Class.forName("net.ethandankiw.nodes.server.NameServer")
				.getDeclaredMethod("handleClient", Socket.class);
		method.setAccessible(true);
		method.invoke(null, mock(Socket.class));

		// Assert: Verify that the closeConnection method was called exactly once
		clientSocketUtilsMock.verify(() -> ClientSocketUtils.closeConnection(any(Socket.class)), times(1));
	}
}