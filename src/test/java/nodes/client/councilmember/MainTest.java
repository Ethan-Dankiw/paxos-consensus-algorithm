package nodes.client.councilmember;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.AbstractMap;
import java.util.Collections;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import net.ethandankiw.core.crypto.KeyManager;
import net.ethandankiw.core.messaging.MessageSecurity;
import net.ethandankiw.core.messaging.MessageSerializer;
import net.ethandankiw.core.parser.config.ConfigParser;
import net.ethandankiw.core.socket.ClientSocketUtils;
import net.ethandankiw.core.socket.OutputStreamUtils;
import net.ethandankiw.data.records.message.MessageSignature;
import net.ethandankiw.nodes.client.CouncilMember;

class MainTest {

	private final ByteArrayOutputStream errContent = new ByteArrayOutputStream();
	private final PrintStream originalErr = System.err;

	private MockedStatic<KeyManager> keyManagerMock;
	private MockedStatic<ConfigParser> configParserMock;
	private MockedStatic<ClientSocketUtils> clientSocketUtilsMock;
	private MockedStatic<OutputStreamUtils> outputStreamUtilsMock;
	private MockedStatic<MessageSecurity> messageSignerMock;
	private MockedStatic<MessageSerializer> messageSerializerMock;
	private ServerSocket serverSocket; // A real server socket for the integration test


	@BeforeEach
	void setUp() {
		// Redirect System.err to capture logger output
		System.setErr(new PrintStream(errContent));

		// Setup all mocks. Specific tests will override the behavior they need.
		keyManagerMock = mockStatic(KeyManager.class);
		configParserMock = mockStatic(ConfigParser.class);
		clientSocketUtilsMock = mockStatic(ClientSocketUtils.class);
		outputStreamUtilsMock = mockStatic(OutputStreamUtils.class);
		messageSignerMock = mockStatic(MessageSecurity.class);
		messageSerializerMock = mockStatic(MessageSerializer.class);
	}


	@AfterEach
	void tearDown() throws IOException {
		// Restore System.err
		System.setErr(originalErr);

		// Close all mocks that were created
		if (keyManagerMock != null && !keyManagerMock.isClosed()) {
			keyManagerMock.close();
			keyManagerMock = null;
		}
		if (configParserMock != null && !configParserMock.isClosed()) {
			configParserMock.close();
			configParserMock = null;
		}
		if (clientSocketUtilsMock != null && !clientSocketUtilsMock.isClosed()) {
			clientSocketUtilsMock.close();
			clientSocketUtilsMock = null;
		}
		if (outputStreamUtilsMock != null && !outputStreamUtilsMock.isClosed()) {
			outputStreamUtilsMock.close();
			outputStreamUtilsMock = null;
		}
		if (messageSignerMock != null && !messageSignerMock.isClosed()) {
			messageSignerMock.close();
			messageSignerMock = null;
		}
		if (messageSerializerMock != null && !messageSerializerMock.isClosed()) {
			messageSerializerMock.close();
			messageSerializerMock = null;
		}

		// Close the server socket if it was opened for the integration test
		if (serverSocket != null && !serverSocket.isClosed()) {
			serverSocket.close();
		}
	}


	private void setupDefaultSuccessMocks() {
		// Enable the publicKey manager mock if it exists and isn't closed
		if (keyManagerMock != null && !keyManagerMock.isClosed()) {
			keyManagerMock.when(KeyManager::generateKeys).thenReturn(true);
			keyManagerMock.when(KeyManager::getEncodedPublicKey).thenReturn("test-publicKey");
		}

		// Enable the config parser mock if it exists and isn't closed
		if (configParserMock != null && !configParserMock.isClosed()) {
			configParserMock.when(ConfigParser::init).thenReturn(true);
			Map<String, Map.Entry<String, Integer>> serverConfig = Collections.singletonMap("connection", new AbstractMap.SimpleEntry<>("localhost", 1234));
			configParserMock.when(ConfigParser::parseServerConfig).thenReturn(serverConfig);
		}

		// Enable the client socket mock if it exists and isn't closed
		if (clientSocketUtilsMock != null && !clientSocketUtilsMock.isClosed()) {
			Socket mockSocket = mock(Socket.class);
			clientSocketUtilsMock.when(() -> ClientSocketUtils.createSocket(anyString(), anyInt()))
								 .thenReturn(mockSocket);
			clientSocketUtilsMock.when(() -> ClientSocketUtils.closeConnection(any(Socket.class))).thenReturn(true);
		}

		// Enable the output stream mock if it exists and isn't closed
		if (outputStreamUtilsMock != null && !outputStreamUtilsMock.isClosed()) {
			outputStreamUtilsMock.when(() -> OutputStreamUtils.getOutputStream(any(Socket.class)))
								 .thenReturn(mock(OutputStream.class));
			outputStreamUtilsMock.when(() -> OutputStreamUtils.writeOutputStream(any(OutputStream.class), anyString()))
								 .thenReturn("serialized-message".getBytes().length);
		}

		// Enable the message serializer mock if it exists and isn't closed
		if (messageSerializerMock != null && !messageSerializerMock.isClosed()) {
			messageSerializerMock.when(() -> MessageSerializer.serialize(any())).thenReturn("serialized-message");
			messageSerializerMock.when(() -> MessageSerializer.serializePayload(any()))
								 .thenReturn("serialized-payload");
		}

		// Enable the message signer mock if it exists and isn't closed
		if (messageSignerMock != null && !messageSignerMock.isClosed()) {
			messageSignerMock.when(() -> MessageSecurity.signData(anyString()))
							 .thenReturn(mock(MessageSignature.class));
		}
	}


	@Test
	void testMain_successfulExecution() throws IOException, InterruptedException {
		// --- Setup for Integration Test ---
		// Close the mock for ClientSocketUtils because we want to test the REAL connection.
		clientSocketUtilsMock.close();

		// Start a real, lightweight server on our test port.
		serverSocket = new ServerSocket(1234);
		Thread serverThread = new Thread(() -> {
			try (Socket client = serverSocket.accept()) {
				// Server accepts the connection and immediately closes it.
			} catch (IOException e) {
				// Suppress exceptions during test shutdown.
			}
		});
		serverThread.start();

		// Use the default mocks for all other dependencies that are not under test.
		setupDefaultSuccessMocks();

		// --- Act ---
		// Run the client's main method. It will now connect to our real test server.
		CouncilMember.main(new String[] {});
		serverThread.join(500); // Wait for the server to finish its interaction.

		// --- Assert ---
		// Check the log output for the success message from the REAL ClientSocketUtils.
		assertTrue(errContent.toString().contains("Successfully connected to server at localhost:1234"));
	}


	@Test
	void testMain_keyGenerationFails() {
		setupDefaultSuccessMocks();
		keyManagerMock.when(KeyManager::generateKeys).thenReturn(false);
		CouncilMember.main(new String[] {});
		assertTrue(errContent.toString().contains("Unable to generate RSA keys for the CouncilMember"));
	}


	@Test
	void testMain_configInitFails() {
		setupDefaultSuccessMocks();
		configParserMock.when(ConfigParser::init).thenReturn(false);
		CouncilMember.main(new String[] {});
		assertTrue(errContent.toString()
							 .contains("Unable to initialise the file reader for parsing configuration files"));
	}


	@Test
	void testMain_serverConfigIsNull() {
		setupDefaultSuccessMocks();
		configParserMock.when(ConfigParser::parseServerConfig).thenReturn(null);
		CouncilMember.main(new String[] {});
		assertTrue(errContent.toString().contains("Connection config to the NameServer could not be parsed"));
	}


	@Test
	void testMain_connectionInfoIsNull() {
		setupDefaultSuccessMocks();
		configParserMock.when(ConfigParser::parseServerConfig).thenReturn(Collections.emptyMap());
		CouncilMember.main(new String[] {});
		assertTrue(errContent.toString().contains("Connection info to the name server does not exist"));
	}


	@Test
	void testMain_clientSocketIsNull() {
		setupDefaultSuccessMocks();
		clientSocketUtilsMock.when(() -> ClientSocketUtils.createSocket(anyString(), anyInt())).thenReturn(null);
		CouncilMember.main(new String[] {});
		assertTrue(errContent.toString().contains("Unable to make a connection to the server"));
	}


	@Test
	void testMain_publicKeyIsNull() {
		setupDefaultSuccessMocks();
		keyManagerMock.when(KeyManager::getEncodedPublicKey).thenReturn(null);
		CouncilMember.main(new String[] {});
		assertTrue(errContent.toString().contains("Base64 encoded public key does not exist"));
	}


	@Test
	void testMain_messageSigningFails() {
		setupDefaultSuccessMocks();
		messageSignerMock.when(() -> MessageSecurity.signData(anyString())).thenReturn(null);
		CouncilMember.main(new String[] {});
		assertTrue(errContent.toString().contains("Message payload could not be signed"));
	}


	@Test
	void testMain_outputStreamIsNull() {
		setupDefaultSuccessMocks();
		outputStreamUtilsMock.when(() -> OutputStreamUtils.getOutputStream(any(Socket.class))).thenReturn(null);
		CouncilMember.main(new String[] {});
		assertTrue(errContent.toString()
							 .contains("Unable to send public key to server as client output stream does not exist"));
	}


	@Test
	void testMain_writeOutputStreamFails() {
		setupDefaultSuccessMocks();
		outputStreamUtilsMock.when(() -> OutputStreamUtils.writeOutputStream(any(OutputStream.class), anyString()))
							 .thenReturn(0);
		CouncilMember.main(new String[] {});
		assertTrue(errContent.toString().contains("does not match the message length"));
	}
}