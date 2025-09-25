package core.socket.stream.output;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.ethandankiw.core.socket.ClientSocketUtils;
import net.ethandankiw.core.socket.OutputStreamUtils;
import net.ethandankiw.core.socket.ServerSocketUtils;

class GetOutputStreamTest {

	// Host for clients to connect to the server
	private static final String VALID_HOST = "localhost";

	// Port the ServerSocket will listen on for these tests
	private static final Integer VALID_PORT = 8081;

	// ServerSocket instance used by each test and created in @BeforeEach
	private ServerSocket server = null;


	// Create the server before each test so the port is bound and ready
	@BeforeEach
	void setup() {
		// Create a server socket
		ServerSocket socket = ServerSocketUtils.createSocket(VALID_HOST, VALID_PORT);

		// Validate that the server socket is created
		Assertions.assertNotNull(socket, "Server socket does not exist when it should");

		// Store the socket globally
		server = socket;
	}


	// Close and wipe the server after each test so ports free up for other tests
	@AfterEach
	void teardown() {
		// Try to close the server socket using the project's wrapper
		boolean success = ServerSocketUtils.closeConnection(server);

		// Verify the server socket closed successfully
		Assertions.assertTrue(success, "Unable to close server connection");

		// Clear the reference for safety
		server = null;
	}


	// Test that the server-side accepted client socket can provide an OutputStream
	@Test
	void testServerSideClientGetOutputStream() throws InterruptedException {
		// Latch used to block until server thread has verified the stream
		CountDownLatch latch = new CountDownLatch(1);

		// Server-side thread: accept the connection and retrieve its OutputStream
		Thread serverThread = new Thread(() -> {
			// Accept a connection from a client
			Socket socket = ServerSocketUtils.acceptConnection(server);

			// Check that the socket exists
			Assertions.assertNotNull(socket, "Server-side client socket should not be null but was");

			// Verify that the client is connected
			Assertions.assertTrue(socket.isConnected(), "Server-side client should be connected");

			// Attempt to get the output stream via the utility being tested
			OutputStream stream = OutputStreamUtils.getOutputStream(socket);

			// Verify the returned Optional contains a stream (happy path)
			Assertions.assertNotNull(stream, "Output stream should exist but doesn't");

			// Signal the main test thread that the server-side check is complete
			latch.countDown();

			// Close the accepted connection using the project's ClientSocketUtils wrapper
			boolean closed = ClientSocketUtils.closeConnection(socket);

			// Ensure the server-side client socket close succeeded
			Assertions.assertTrue(closed, "Server-side client socket should have closed but didn't");
		});

		// Client-side thread: connect to the server so the server can accept
		Thread clientThread = new Thread(() -> {
			// Get the client socket
			Socket socket = ClientSocketUtils.createSocket(VALID_HOST, VALID_PORT);

			// Check that the socket exists
			Assertions.assertNotNull(socket, "Client socket should not be null but was");

			// Verify that the client is connected
			Assertions.assertTrue(socket.isConnected(), "Client should be connected");

			// Close the client socket (server thread will still have its accepted socket)
			boolean clientClosed = ClientSocketUtils.closeConnection(socket);

			// Verify the client closed cleanly
			Assertions.assertTrue(clientClosed, "Client socket should have closed but didn't");
		});

		// Start server thread to wait for the client
		serverThread.start();

		// Start client thread to connect to the server
		clientThread.start();

		// Wait up to 1s for the server thread to confirm it obtained the stream
		boolean completed = latch.await(1000, TimeUnit.MILLISECONDS);

		// Verify the server-side path completed before the timeout
		Assertions.assertTrue(completed, "Get output stream operation should have completed.");
	}


	// Test retrieving an OutputStream from the client-side socket (no server-side action required)
	@Test
	void testClientGetOutputStream() {
		// Get the client socket
		Socket socket = ClientSocketUtils.createSocket(VALID_HOST, VALID_PORT);

		// Check that the socket exists
		Assertions.assertNotNull(socket, "Client socket should not be null but was");

		// Verify that the client is connected
		Assertions.assertTrue(socket.isConnected(), "Client should be connected");

		// Attempt to get the output stream via the utility being tested
		OutputStream stream = OutputStreamUtils.getOutputStream(socket);

		// Verify the returned Optional contains a stream (happy path)
		Assertions.assertNotNull(stream, "Output stream should exist but doesn't");

		// Close the client socket as cleanup
		boolean closed = ClientSocketUtils.closeConnection(socket);

		// Confirm the client socket closed
		Assertions.assertTrue(closed, "Client socket should have closed but didn't");
	}


	// Test that asking for an OutputStream on a closed socket returns an empty Optional
	@Test
	void testClosedSocketGetOutputStream() {
		// Get the client socket
		Socket socket = ClientSocketUtils.createSocket(VALID_HOST, VALID_PORT);

		// Check that the socket exists
		Assertions.assertNotNull(socket, "Client socket should not be null but was");

		// Verify that the client is connected
		Assertions.assertTrue(socket.isConnected(), "Client should be connected");

		// Close the client socket
		boolean clientClosed = ClientSocketUtils.closeConnection(socket);

		// Verify the client closed cleanly
		Assertions.assertTrue(clientClosed, "Client socket should have closed but didn't");

		// Try to obtain an OutputStream using the utility; closed socket should not produce one
		OutputStream stream = OutputStreamUtils.getOutputStream(socket);

		// Validate the returned Optional is empty when the socket is closed
		Assertions.assertNull(stream, "Output stream should be empty for closed socket");
	}


	// Test that if socket.getOutputStream() throws an IOException the utility returns Optional.empty()
	@Test
	void testGetOutputStreamIOException() throws IOException {
		// Create a Mockito mock of Socket
		Socket mockSocket = mock(Socket.class);

		// Configure the mock to throw IOException when getOutputStream() is called
		when(mockSocket.getOutputStream()).thenThrow(new IOException("simulated IO failure"));

		// Try to obtain an OutputStream using the utility; closed socket should not produce one
		OutputStream stream = OutputStreamUtils.getOutputStream(mockSocket);

		// Validate the returned Optional is empty when the socket is closed
		Assertions.assertNull(stream, "Output stream should be empty for closed socket");
	}


	// Test retrieving an OutputStream, closing that stream, and ensuring close succeeds (closed output stream case)
	@Test
	void testGetThenCloseOutputStream() {
		// Get the client socket
		Socket socket = ClientSocketUtils.createSocket(VALID_HOST, VALID_PORT);

		// Check that the socket exists
		Assertions.assertNotNull(socket, "Client socket should not be null but was");

		// Verify that the client is connected
		Assertions.assertTrue(socket.isConnected(), "Client should be connected");

		// Attempt to get the output stream via the utility being tested
		OutputStream stream = OutputStreamUtils.getOutputStream(socket);

		// Verify the returned Optional contains a stream (happy path)
		Assertions.assertNotNull(stream, "Output stream should exist but doesn't");

		// Attempt to close the output stream
		boolean closed = OutputStreamUtils.closeOutputStream(stream);

		// Verify that the stream was closed
		Assertions.assertTrue(closed, "Closing the obtained output stream should succeed");

		// Close the client socket
		boolean clientClosed = ClientSocketUtils.closeConnection(socket);

		// Verify the client closed cleanly
		Assertions.assertTrue(clientClosed, "Client socket should have closed but didn't");
	}
}
