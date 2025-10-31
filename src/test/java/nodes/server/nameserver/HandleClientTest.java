package nodes.server.nameserver;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.net.Socket;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import net.ethandankiw.core.messaging.MessageFactory;
import net.ethandankiw.core.messaging.MessageVerifier;
import net.ethandankiw.core.socket.InputStreamUtils;
import net.ethandankiw.data.messages.handshake.PublicKeyMessage;

class HandleClientTest {

	private final ByteArrayOutputStream errContent = new ByteArrayOutputStream();
	private final PrintStream originalErr = System.err;
	private MockedStatic<InputStreamUtils> inputStreamUtilsMock;
	private MockedStatic<MessageFactory> messageFactoryMock;
	private MockedStatic<MessageVerifier> messageVerifierMock;


	@BeforeEach
	void setUp() {
		System.setErr(new PrintStream(errContent));
		inputStreamUtilsMock = mockStatic(InputStreamUtils.class);
		messageFactoryMock = mockStatic(MessageFactory.class);
		messageVerifierMock = mockStatic(MessageVerifier.class);
	}


	@AfterEach
	void tearDown() {
		System.setErr(originalErr);
		inputStreamUtilsMock.close();
		messageFactoryMock.close();
		messageVerifierMock.close();
	}


	private Method getHandleClientMethod() throws ClassNotFoundException, NoSuchMethodException {
		Method method = Class.forName("net.ethandankiw.nodes.server.NameServer")
							 .getDeclaredMethod("handleClient", Socket.class);
		method.setAccessible(true);
		return method;
	}


	@Test
	void testHandleClient_inputStreamIsNull() throws Exception {
		inputStreamUtilsMock.when(() -> InputStreamUtils.getInputStream(any(Socket.class))).thenReturn(null);
		getHandleClientMethod().invoke(null, mock(Socket.class));
		assertTrue(errContent.toString()
							 .contains("Unable to retrieve public key from the client as the input stream does not exist"));
	}


	@Test
	void testHandleClient_readInputIsNull() throws Exception {
		inputStreamUtilsMock.when(() -> InputStreamUtils.getInputStream(any(Socket.class)))
							.thenReturn(mock(InputStream.class));
		inputStreamUtilsMock.when(() -> InputStreamUtils.readInputStream(any(InputStream.class))).thenReturn(null);
		getHandleClientMethod().invoke(null, mock(Socket.class));
		assertTrue(errContent.toString().contains("No data was sent from the client"));
	}


	@Test
	void testHandleClient_messageIsNull() throws Exception {
		inputStreamUtilsMock.when(() -> InputStreamUtils.getInputStream(any(Socket.class)))
							.thenReturn(mock(InputStream.class));
		inputStreamUtilsMock.when(() -> InputStreamUtils.readInputStream(any(InputStream.class)))
							.thenReturn("some input");
		messageFactoryMock.when(() -> MessageFactory.fromJson(anyString())).thenReturn(null);
		getHandleClientMethod().invoke(null, mock(Socket.class));
		assertTrue(errContent.toString().contains("Unable to parse client message"));
	}


	@Test
	void testHandleClient_verificationFails() throws Exception {
		inputStreamUtilsMock.when(() -> InputStreamUtils.getInputStream(any(Socket.class)))
							.thenReturn(mock(InputStream.class));
		inputStreamUtilsMock.when(() -> InputStreamUtils.readInputStream(any(InputStream.class)))
							.thenReturn("some input");
		messageFactoryMock.when(() -> MessageFactory.fromJson(anyString())).thenReturn(mock(PublicKeyMessage.class));
		messageVerifierMock.when(() -> MessageVerifier.verify(any(), any())).thenReturn(false);

		getHandleClientMethod().invoke(null, mock(Socket.class));
		assertTrue(errContent.toString().contains("Unable to verify client message"));
	}
}