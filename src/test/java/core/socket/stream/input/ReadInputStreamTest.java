package core.socket.stream.input;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.ethandankiw.core.socket.ClientSocketUtils;
import net.ethandankiw.core.socket.InputStreamUtils;
import net.ethandankiw.core.socket.ServerSocketUtils;

class ReadInputStreamTest {

	// The string value used for writing from client to server
	private static final String CLIENT_TO_SERVER_STRING = "Hi from client";

	// The string value used for writing from server to client
	private static final String SERVER_TO_CLIENT_STRING = "Hi from Server";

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


	// Test that a server-side client socket can read data from a client
	@Test
	void testServerSideClientInputStreamRead() throws InterruptedException, IllegalArgumentException {
		// Latch to synchronize the client and server threads
		CountDownLatch readCompletedLatch = new CountDownLatch(1);

		// Start a new thread for accepting client connections
		Thread serverThread = new Thread(() -> {
			// Accept a connection from a client
			Socket socket = ServerSocketUtils.acceptConnection(server);

			// Check that the socket exists
			Assertions.assertNotNull(socket, "Server-side client socket should not be null but was");

			// Verify that the client is connected
			Assertions.assertTrue(socket.isConnected(), "Server-side client should be connected");

			// Get the input stream and attempt to read
			InputStream stream = InputStreamUtils.getInputStream(socket);

			// Verify that the input was able to be fetched
			Assertions.assertNotNull(stream, "Input stream should exist");

			// Verify that no exception is thrown
			Assertions.assertDoesNotThrow(() -> {
				// Read from the stream
				String receivedString = InputStreamUtils.readInputStream(stream);

				// Verify that the correct string was written
				Assertions.assertEquals(CLIENT_TO_SERVER_STRING, receivedString, "Incorrect string was written to client socket");
			});

			// Count down the latch after the read attempt
			readCompletedLatch.countDown();

			// Close the client socket
			boolean serverClientClosed = ClientSocketUtils.closeConnection(socket);

			// Check that the close was successful
			Assertions.assertTrue(serverClientClosed, "Server-side client socket should have closed but didn't");
		});

		// Start a new thread for to connect to the server
		Thread clientThread = new Thread(() -> {
			// Get the client socket
			Socket socket = ClientSocketUtils.createSocket(VALID_HOST, VALID_PORT);

			// Check that the socket exists
			Assertions.assertNotNull(socket, "Client socket should not be null but was");

			// Verify that the client is connected
			Assertions.assertTrue(socket.isConnected(), "Client should be connected");

			// Verify that write did not fail
			Assertions.assertDoesNotThrow(() -> {
				OutputStream stream = socket.getOutputStream();
				// Write a string to the output stream
				stream.write(CLIENT_TO_SERVER_STRING.getBytes(StandardCharsets.UTF_8));
				// Close the output socket
				stream.close();
			});

			// Close the client socket
			boolean clientClosed = ClientSocketUtils.closeConnection(socket);

			// Check that the close was successful
			Assertions.assertTrue(clientClosed, "Client socket should have closed but didn't");
		});

		// Start the server thread
		serverThread.start();

		// Start the client thread
		clientThread.start();

		// Wait for the server to read and finish the test
		boolean earlyFinish = readCompletedLatch.await(1000, TimeUnit.MILLISECONDS);

		// Assert that the test completed
		Assertions.assertTrue(earlyFinish, "Read operation should have completed.");
	}


	// Test that a client socket can read data from a server socket
	@Test
	void testClientInputStreamRead() throws InterruptedException, IllegalArgumentException {
		// Latch to synchronize the client and server threads
		CountDownLatch readCompletedLatch = new CountDownLatch(1);

		// Start a new thread for accepting client connections
		Thread serverThread = new Thread(() -> {
			// Accept a connection from a client
			Socket socket = ServerSocketUtils.acceptConnection(server);

			// Check that the socket exists
			Assertions.assertNotNull(socket, "Server-side client socket should not be null but was");

			// Verify that the client is connected
			Assertions.assertTrue(socket.isConnected(), "Server-side client should be connected");

			// Verify that write did not fail
			Assertions.assertDoesNotThrow(() -> {
				OutputStream stream = socket.getOutputStream();
				// Write a string to the output stream
				stream.write(SERVER_TO_CLIENT_STRING.getBytes(StandardCharsets.UTF_8));
				// Close the output socket
				stream.close();
			});

			// Close the client socket
			boolean clientSuccess = ClientSocketUtils.closeConnection(socket);

			// Check that the close was successful
			Assertions.assertTrue(clientSuccess, "Client socket should have closed but didn't");
		});

		// Start a new thread for to connect to the server
		Thread clientThread = new Thread(() -> {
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

			// Verify that no exception is thrown
			Assertions.assertDoesNotThrow(() -> {
				// Read from the stream
				String receivedString = InputStreamUtils.readInputStream(stream);

				// Verify that the correct string was written
				Assertions.assertEquals(SERVER_TO_CLIENT_STRING, receivedString, "Incorrect string was written to client socket");
			});

			// Close the input stream
			boolean streamClosed = InputStreamUtils.closeInputStream(stream);

			// Verify that the stream was closed
			Assertions.assertTrue(streamClosed, "Client input stream should be closed but wasn't");

			// Count down the latch after the read attempt
			readCompletedLatch.countDown();

			// Close the client socket
			boolean clientSuccess = ClientSocketUtils.closeConnection(socket);

			// Check that the close was successful
			Assertions.assertTrue(clientSuccess, "Client socket should have closed but " + "didn't");
		});

		// Start the server thread
		serverThread.start();

		// Start the client thread
		clientThread.start();

		// Wait for the client to read and finish the test
		boolean earlyFinish = readCompletedLatch.await(5000, TimeUnit.MILLISECONDS);

		// Assert that the test completed
		Assertions.assertTrue(earlyFinish, "Read operation should have completed.");
	}// Test that a server-side client socket can read data from a client


	@Test
	void testServerSideIOException() throws InterruptedException, IllegalArgumentException {
		// Latch to synchronize the client and server threads
		CountDownLatch readCompletedLatch = new CountDownLatch(1);

		// Start a new thread for accepting client connections
		Thread serverThread = new Thread(() -> {
			// Accept a connection from a client
			Socket socket = ServerSocketUtils.acceptConnection(server);

			// Check that the socket exists
			Assertions.assertNotNull(socket, "Server-side client socket should not be null but was");

			// Verify that the client is connected
			Assertions.assertTrue(socket.isConnected(), "Server-side client should be connected");

			// Get the input stream and attempt to read
			InputStream stream = InputStreamUtils.getInputStream(socket);

			// Verify that the input was able to be fetched
			Assertions.assertNotNull(stream, "Input stream should exist");

			// Close the input stream
			boolean streamClosed = InputStreamUtils.closeInputStream(stream);

			// Verify that the stream was closed
			Assertions.assertTrue(streamClosed, "Client input stream should be closed but wasn't");

			// Verify that no exception is thrown
			Assertions.assertDoesNotThrow(() -> {
				// Read from the stream
				String receivedString = InputStreamUtils.readInputStream(stream);

				// Verify that only one byte was written
				Assertions.assertNull(receivedString, "A null string should be returned from a closed stream");
			});

			// Count down the latch after the read attempt
			readCompletedLatch.countDown();

			// Close the client socket
			boolean serverClientClosed = ClientSocketUtils.closeConnection(socket);

			// Check that the close was successful
			Assertions.assertTrue(serverClientClosed, "Server-side client socket should have closed but didn't");
		});

		// Start a new thread for to connect to the server
		Thread clientThread = new Thread(() -> {
			// Get the client socket
			Socket socket = ClientSocketUtils.createSocket(VALID_HOST, VALID_PORT);

			// Check that the socket exists
			Assertions.assertNotNull(socket, "Client socket should not be null but was");

			// Verify that the client is connected
			Assertions.assertTrue(socket.isConnected(), "Client should be connected");

			// Close the client socket
			boolean clientClosed = ClientSocketUtils.closeConnection(socket);

			// Check that the close was successful
			Assertions.assertTrue(clientClosed, "Client socket should have closed but didn't");
		});

		// Start the server thread
		serverThread.start();

		// Start the client thread
		clientThread.start();

		// Wait for the server to read and finish the test
		boolean earlyFinish = readCompletedLatch.await(1000, TimeUnit.MILLISECONDS);

		// Assert that the test completed
		Assertions.assertTrue(earlyFinish, "Read operation should have completed.");
	}


	// Test that a client socket handles an already closed input stream
	@Test
	void testIOExceptionOnClient() throws IllegalArgumentException {
		// Latch to synchronize the client and server threads
		CountDownLatch readCompletedLatch = new CountDownLatch(1);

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

		// Verify that no exception is thrown
		Assertions.assertDoesNotThrow(() -> {
			// Read from the stream
			String receivedString = InputStreamUtils.readInputStream(stream);

			// Verify that only one byte was written
			Assertions.assertNull(receivedString, "A null string should be returned from a closed stream");
		});

		// Count down the latch after the read attempt
		readCompletedLatch.countDown();

		// Close the client socket
		boolean clientSuccess = ClientSocketUtils.closeConnection(socket);

		// Check that the close was successful
		Assertions.assertTrue(clientSuccess, "Client socket should have closed but " + "didn't");
	}
}
