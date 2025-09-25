package core.socket.client;

import java.net.ServerSocket;
import java.net.Socket;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.ethandankiw.core.socket.ClientSocketUtils;
import net.ethandankiw.core.socket.ServerSocketUtils;

class CreateClientSocketTest {

	// Define the host values for client socket creation
	private static final String VALID_HOST = "localhost";
	private static final String UNKNOWN_HOST = "externalhost";

	// Define the port values for client socket creation
	private static final Integer VALID_PORT = 8080;
	private static final Integer UNKNOWN_PORT = 8081;
	private static final Integer ZERO_PORT = 0;
	private static final Integer NEGATIVE_PORT = -1;
	private static final Integer LARGE_PORT = 90000;

	// Define the server socket to make the connection to
	private ServerSocket server = null;


	// Before each test, create a server socket connection
	@BeforeEach
	void setup() {
		// Create a server socket
		ServerSocket socket = ServerSocketUtils.createSocket(VALID_HOST, VALID_PORT);

		// Validate that the server socket is created
		Assertions.assertNotNull(socket, "Server socket does not exist when it should");

		// Store the socket globally
		server = socket;
	}


	// After each test close the server socket connection
	@AfterEach
	void teardown() {
		// Attempt to close the server connection
		boolean success = ServerSocketUtils.closeConnection(server);

		// Validate that the server socket was closed
		Assertions.assertTrue(success, "Unable to close server connection");

		// Clear the server socket
		server = null;
	}


	// Test valid client port creation
	@Test
	void testValidCreation() {
		// Get the client socket
		Socket socket = ClientSocketUtils.createSocket(VALID_HOST, VALID_PORT);

		// Check that the socket exists
		Assertions.assertNotNull(socket, "Client socket should not be null but was");

		// Verify that the client is connected
		Assertions.assertTrue(socket.isConnected(), "Client should be connected");

		// Close the client socket
		boolean success = ClientSocketUtils.closeConnection(socket);

		// Check that the close was successful
		Assertions.assertTrue(success, "Client socket should have closed but " + "didn't");
	}


	// Test valid client port creation but already in use
	@Test
	void testAlreadyInUse() {
		// Get the client socket
		Socket socket = ClientSocketUtils.createSocket(VALID_HOST, VALID_PORT);

		// Check that the socket exists
		Assertions.assertNotNull(socket, "Client socket should not be null but was");

		// Verify that the client is connected
		Assertions.assertTrue(socket.isConnected(), "Client should be connected");

		// Get the client socket
		Socket dupeSocket = ClientSocketUtils.createSocket(VALID_HOST, VALID_PORT);

		// Check that the socket exists
		Assertions.assertNotNull(dupeSocket, "Client socket should not be null but was");

		// Close the client socket
		boolean success = ClientSocketUtils.closeConnection(socket);

		// Check that the close was successful
		Assertions.assertTrue(success, "Client socket should have closed but " + "didn't");

		// Close the client socket
		boolean dupeSuccess = ClientSocketUtils.closeConnection(dupeSocket);

		// Check that the close was successful
		Assertions.assertTrue(dupeSuccess, "Client socket should have closed but " + "didn't");
	}


	// Test a valid host, and unknown port
	@Test
	void testValidHostUnknownPort() {
		// Get the client socket
		Socket socket = ClientSocketUtils.createSocket(VALID_HOST, UNKNOWN_PORT);

		// Check that the socket doesn't exist
		Assertions.assertNull(socket, "Client socket should not exist but does");
	}


	// Test a valid host, and zero port
	@Test
	void testValidHostZeroPort() {
		// Get the client socket
		Socket socket = ClientSocketUtils.createSocket(VALID_HOST, ZERO_PORT);

		// Check that the socket doesn't exist
		Assertions.assertNull(socket, "Client socket should not exist but does");
	}


	// Test a valid host, and negative port
	@Test
	void testValidHostNegativePort() {
		// Get the client socket
		Socket socket = ClientSocketUtils.createSocket(VALID_HOST, NEGATIVE_PORT);

		// Check that the socket doesn't exist
		Assertions.assertNull(socket, "Client socket should not exist but does");
	}


	// Test a valid host, and large port
	@Test
	void testValidHostLargePort() {
		// Get the client socket
		Socket socket = ClientSocketUtils.createSocket(VALID_HOST, LARGE_PORT);

		// Check that the socket doesn't exist
		Assertions.assertNull(socket, "Client socket should not exist but does");
	}


	// Test an unknown host, and valid port
	@Test
	void testUnknownHostValidPort() {
		// Get the client socket
		Socket socket = ClientSocketUtils.createSocket(UNKNOWN_HOST, VALID_PORT);

		// Check that the socket doesn't exist
		Assertions.assertNull(socket, "Client socket should not exist but does");
	}


	// Test an unknown host, and unknown port
	@Test
	void testUnknownHostUnknownPort() {
		// Get the client socket
		Socket socket = ClientSocketUtils.createSocket(UNKNOWN_HOST, UNKNOWN_PORT);

		// Check that the socket doesn't exist
		Assertions.assertNull(socket, "Client socket should not exist but does");
	}
}
