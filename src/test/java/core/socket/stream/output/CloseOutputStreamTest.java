package core.socket.stream.output;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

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

class CloseOutputStreamTest {

	// Host for client socket creation
	private static final String VALID_HOST = "localhost";

	// Port for the server used by these tests
	private static final Integer VALID_PORT = 8083;

	// ServerSocket instance for tests
	private ServerSocket server = null;


	// Create the server before each test
	@BeforeEach
	void setup() {
		// Create a server socket
		ServerSocket socket = ServerSocketUtils.createSocket(VALID_HOST, VALID_PORT);

		// Validate that the server socket is created
		Assertions.assertNotNull(socket, "Server socket does not exist when it should");

		// Store the socket globally
		server = socket;
	}


	// Close the server after each test
	@AfterEach
	void teardown() {
		// Close the server socket using wrapper
		boolean success = ServerSocketUtils.closeConnection(server);

		// Verify close succeeded
		Assertions.assertTrue(success, "Unable to close server connection");

		// Null out reference
		server = null;
	}


	// Test closing an OutputStream obtained from the server-side accepted socket
	@Test
	void testServerSideCloseOutputStream() throws InterruptedException {
		// Latch to coordinate the threads
		CountDownLatch latch = new CountDownLatch(1);

		// Server thread: accept then close the accepted socket's OutputStream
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

			// Attempt to close the output stream
			boolean closeStream = OutputStreamUtils.closeOutputStream(stream);

			// Verify that the output stream was closed
			Assertions.assertTrue(closeStream, "Server-side client socket not closed");

			// Signal completion
			latch.countDown();

			// Close accepted socket
			boolean clientClosed = ClientSocketUtils.closeConnection(socket);
			Assertions.assertTrue(clientClosed, "Server-side client socket should have closed but didn't");
		});

		// Client thread: create a client connection so server can accept
		Thread clientThread = new Thread(() -> {
			// Get the client socket
			Socket socket = ClientSocketUtils.createSocket(VALID_HOST, VALID_PORT);

			// Check that the socket exists
			Assertions.assertNotNull(socket, "Client socket should not be null but was");

			// Verify that the client is connected
			Assertions.assertTrue(socket.isConnected(), "Client should be connected");

			// Close the client socket
			boolean closed = ClientSocketUtils.closeConnection(socket);

			// Assert it closed successfully
			Assertions.assertTrue(closed, "Client socket not closed");
		});

		// Start threads
		serverThread.start();
		clientThread.start();

		// Wait for server thread completion
		boolean completed = latch.await(1000, TimeUnit.MILLISECONDS);
		Assertions.assertTrue(completed, "Close output stream operation should have completed.");
	}


	// Test closing an OutputStream on the client-side
	@Test
	void testClientSideCloseOutputStream() {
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
		boolean closeStream = OutputStreamUtils.closeOutputStream(stream);

		// Verify that the output stream was closed
		Assertions.assertTrue(closeStream, "Server-side client socket not closed");

		// Close the socket as cleanup
		boolean socketClosed = ClientSocketUtils.closeConnection(socket);
		Assertions.assertTrue(socketClosed, "Client socket should have closed but didn't");
	}


	// Test closing an already closed OutputStream — should return true (close() is idempotent)
	@Test
	void testCloseAlreadyClosedOutputStream() {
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
		boolean closeStream = OutputStreamUtils.closeOutputStream(stream);

		// Verify that the output stream was closed
		Assertions.assertTrue(closeStream, "Server-side client socket not closed");

		// Attempt to close the output stream
		boolean dupeCloseStream = OutputStreamUtils.closeOutputStream(stream);

		// Verify that the output stream was closed
		Assertions.assertTrue(dupeCloseStream, "Server-side client socket not closed");

		// Close the client socket
		boolean closed = ClientSocketUtils.closeConnection(socket);

		// Assert it closed successfully
		Assertions.assertTrue(closed, "Client socket not closed");
	}


	// Test that attempting to get/close an OutputStream for a closed socket results in empty optional/cleanup
	@Test
	void testCloseOutputStreamForClosedSocket() {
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

		// Close the socket
		boolean closedSocket = ClientSocketUtils.closeConnection(socket);

		// Verify that the socket was closed
		Assertions.assertTrue(closedSocket, "Client socket should have closed but didn't");

		// Attempt to close the output stream
		boolean closeStream = OutputStreamUtils.closeOutputStream(stream);

		// Verify that the output stream was closed
		Assertions.assertTrue(closeStream, "Server-side client socket not closed");
	}


	// Test that an IOException thrown by OutputStream.close() results in the utility returning false
	@Test
	void testIOExceptionOnClose() throws IOException {
		// Create a mock OutputStream that throws an IOException when close() is called
		OutputStream mockOut = mock(OutputStream.class);

		// Configure the mock to throw on close()
		doThrow(new IOException("fail")).when(mockOut)
										.close();

		// Attempt to close the mock via the utility — should return false due to the IOException
		boolean closed = OutputStreamUtils.closeOutputStream(mockOut);
		Assertions.assertFalse(closed, "IOException should return false on close");
	}
}
