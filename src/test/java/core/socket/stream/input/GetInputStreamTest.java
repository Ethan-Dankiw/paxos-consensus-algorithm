package core.socket.stream.input;

import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import net.ethandankiw.core.socket.ClientSocketUtils;
import net.ethandankiw.core.socket.InputStreamUtils;
import net.ethandankiw.core.socket.ServerSocketUtils;

class GetInputStreamTest {

	// Define the host values for client socket creation
	private static final String VALID_HOST = "localhost";

	// Define the port values for server socket creation
	private static final Integer VALID_PORT = 8080;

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


	// Test a valid fetch of the client socket input stream
	@Test
	void testFetchValidInputStream() throws InterruptedException {
		// Latch to synchronize the client and server threads
		CountDownLatch clientConnectedLatch = new CountDownLatch(1);
		AtomicReference<Socket> clientSocketRef = new AtomicReference<>();

		// Start a new server thread for accepting client connections
		Thread serverThread = new Thread(() -> {
			// Accept a connection from a client
			Socket socket = ServerSocketUtils.acceptConnection(server);

			// Check that the socket exists
			Assertions.assertNotNull(socket, "Server-side client socket should not be null but was");

			// Verify that the client is connected
			Assertions.assertTrue(socket.isConnected(), "Server-side client should be connected");

			// Store the server side client socket
			clientSocketRef.set(socket);
			clientConnectedLatch.countDown();
		});

		// Start the server thread
		serverThread.start();

		// Get the client socket
		Socket socket = ClientSocketUtils.createSocket(VALID_HOST, VALID_PORT);

		// Check that the socket exists
		Assertions.assertNotNull(socket, "Client socket should not be null but was");

		// Verify that the client is connected
		Assertions.assertTrue(socket.isConnected(), "Client should be connected");

		// Get the input stream and attempt to read
		InputStream stream = InputStreamUtils.getInputStream(socket);

		// Verify that the input was able to be fetched
		Assertions.assertNotNull(stream, "Input stream should exist");

		// Close the client socket
		boolean clientSuccess = ClientSocketUtils.closeConnection(socket);

		// Check that the close was successful
		Assertions.assertTrue(clientSuccess, "Client socket should have closed but didn't");

		// Await the countdown latch
		clientConnectedLatch.await();

		// Attempt to close the server side client socket
		boolean success = ClientSocketUtils.closeConnection(clientSocketRef.get());

		// Check if the connection was closed
		Assertions.assertTrue(success, "Server-side client socket should have closed but didn't");
	}


	// Test an invalid fetch of the input stream for a closed client socket
	@Test
	void testInvalidConnection() {
		// Get the client socket
		Socket socket = ClientSocketUtils.createSocket(VALID_HOST, VALID_PORT);

		// Check that the socket exists
		Assertions.assertNotNull(socket, "Client socket should not be null but was");

		// Verify that the client is connected
		Assertions.assertTrue(socket.isConnected(), "Client should be connected");

		// Close the client socket
		boolean clientSuccess = ClientSocketUtils.closeConnection(socket);

		// Check that the close was successful
		Assertions.assertTrue(clientSuccess, "Client socket should have closed but didn't");

		// Get the input stream and attempt to read
		InputStream stream = InputStreamUtils.getInputStream(socket);

		// Verify that the input was able to be fetched
		Assertions.assertNull(stream, "Input stream should not exist on a closed connection");
	}


	// Test an invalid fetch of the closed client socket input stream
	@Test
	void testFetchClosedInputStream() {
		// Get the client socket
		Socket socket = ClientSocketUtils.createSocket(VALID_HOST, VALID_PORT);

		// Check that the socket exists
		Assertions.assertNotNull(socket, "Client socket should not be null but was");

		// Verify that the client is connected
		Assertions.assertTrue(socket.isConnected(), "Client should be connected");

		// Get the input stream and attempt to read
		InputStream stream = InputStreamUtils.getInputStream(socket);

		// Verify that the input was able to be fetched
		Assertions.assertNotNull(stream, "Input stream should exist");

		// Close the input stream
		boolean streamClosed = InputStreamUtils.closeInputStream(stream);

		// Verify that the stream was closed
		Assertions.assertTrue(streamClosed, "Client input stream should be closed but wasn't");

		// Get the input stream and attempt to read
		InputStream closedStream = InputStreamUtils.getInputStream(socket);

		// Verify that the input was able to be fetched
		Assertions.assertNull(closedStream, "Input stream should not exist for a closed input stream");

		// Close the client socket
		boolean clientSuccess = ClientSocketUtils.closeConnection(socket);

		// Check that the close was successful
		Assertions.assertTrue(clientSuccess, "Client socket should have closed but didn't");
	}


	// Test the IO exception
	@Test
	void testIOException() throws IOException {
		// Mock the socket class
		Socket socket = Mockito.mock(Socket.class);

		// When the input stream is fetched from the socket, throw a simulated IO exception
		Mockito.doThrow(new IOException("Simulated I/O error"))
			   .when(socket)
			   .getInputStream();

		// Get the input stream and attempt to read
		InputStream closedStream = InputStreamUtils.getInputStream(socket);

		// Verify that the input was able to be fetched
		Assertions.assertNull(closedStream, "Input stream should not exist but does");
	}
}
