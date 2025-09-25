package core.socket.stream.integration;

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
import net.ethandankiw.core.socket.OutputStreamUtils;
import net.ethandankiw.core.socket.ServerSocketUtils;

/**
 * Integration tests to verify bidirectional communication between a client socket and a server-side client socket.
 * These tests check that: - The client can write to the server-side socket and the server can read it - The server-side
 * socket can write back to the client and the client can read it
 */
class ReadWriteStreamTest {

	// The string value used for writing from client to server
	private static final String CLIENT_TO_SERVER_STRING = "Hi from client";

	// The string value used for writing from server to client
	private static final String SERVER_TO_CLIENT_STRING = "Hi from Server";

	// Host used for client socket creation
	private static final String VALID_HOST = "localhost";

	// Port used for server socket creation
	private static final int VALID_PORT = 9090;

	// Server socket instance
	private ServerSocket server = null;


	/**
	 * Before each test, create a server socket listening on VALID_PORT.
	 */
	@BeforeEach
	void setup() {
		// Create a server socket
		ServerSocket socket = ServerSocketUtils.createSocket(VALID_HOST, VALID_PORT);

		// Validate that the server socket is created
		Assertions.assertNotNull(socket, "Server socket does not exist when it should");

		// Store the socket globally
		server = socket;
	}


	/**
	 * After each test, close the server socket.
	 */
	@AfterEach
	void teardown() {
		// Attempt to close the server socket
		boolean closed = ServerSocketUtils.closeConnection(server);

		// Verify that the server socket closed successfully
		Assertions.assertTrue(closed, "Server socket was not closed");

		// Clear reference
		server = null;
	}


	/**
	 * Test that a client can write data to a server-side socket and the server-side socket can successfully read it.
	 */
	@Test
	void testClientWritingToServerAndServerReadingFromClient() throws InterruptedException {
		// Latch to synchronise the completion of the read operation
		CountDownLatch latch = new CountDownLatch(1);

		// Start the server thread to accept a connection and read data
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

			// Assert no exception when reading
			Assertions.assertDoesNotThrow(() -> {
				// Read the bytes sent by the server
				String data = InputStreamUtils.readInputStream(stream);

				// Verify that the data is not null
				Assertions.assertNotNull(data, "Read in data should not be null");

				// Verify the correct byte was received
				Assertions.assertEquals(CLIENT_TO_SERVER_STRING, data, "Server read an unexpected string");
			});

			// Close the server-side client socket
			boolean closed = ClientSocketUtils.closeConnection(socket);

			// Assert it closed successfully
			Assertions.assertTrue(closed, "Server-side client socket not closed");

			// Signal that read is complete
			latch.countDown();
		});

		// Start the client thread to write data to the server
		Thread clientThread = new Thread(() -> {
			// Get the client socket
			Socket socket = ClientSocketUtils.createSocket(VALID_HOST, VALID_PORT);

			// Check that the socket exists
			Assertions.assertNotNull(socket, "Client socket should not be null but was");

			// Verify that the client is connected
			Assertions.assertTrue(socket.isConnected(), "Client should be connected");

			// Get the output stream
			OutputStream stream = OutputStreamUtils.getOutputStream(socket);

			// Verify that the stream exist
			Assertions.assertNotNull(stream, "Output stream should exist but wasn't");

			// Assert no exception when writing
			Assertions.assertDoesNotThrow(() -> {
				// Write to the client
				int bytes = OutputStreamUtils.writeOutputStream(stream, CLIENT_TO_SERVER_STRING);

				// Calculate the bytes send to the server
				byte[] data = CLIENT_TO_SERVER_STRING.getBytes(StandardCharsets.UTF_8);

				// Verify the bytes sent to the client
				Assertions.assertEquals(data.length, bytes, "Client write an unexpected number of bytes");
			});

			// Attempt to close the output stream
			boolean closeStream = OutputStreamUtils.closeOutputStream(stream);

			// Verify that the output stream was closed
			Assertions.assertTrue(closeStream, "Server-side client socket not closed");

			// Close the client socket
			boolean closed = ClientSocketUtils.closeConnection(socket);

			// Assert it closed successfully
			Assertions.assertTrue(closed, "Client socket not closed");
		});

		// Start both threads
		serverThread.start();
		clientThread.start();

		// Wait for the latch to ensure server read is complete
		boolean completed = latch.await(2000, TimeUnit.MILLISECONDS);

		// Assert that the operation completed
		Assertions.assertTrue(completed, "Server did not complete reading from client");
	}


	/**
	 * Test that the server-side socket can write data back to the client and the client can successfully read it.
	 */
	@Test
	void testServerWritingToClientAndClientReadingFromServer() throws InterruptedException {
		// Latch to synchronise the completion of the read operation
		CountDownLatch latch = new CountDownLatch(1);

		// Start the server thread to accept connection and write data
		Thread serverThread = new Thread(() -> {
			// Accept a connection from a client
			Socket socket = ServerSocketUtils.acceptConnection(server);

			// Check that the socket exists
			Assertions.assertNotNull(socket, "Server-side client socket should not be null but was");

			// Verify that the client is connected
			Assertions.assertTrue(socket.isConnected(), "Server-side client should be connected");

			// Get the output stream
			OutputStream stream = OutputStreamUtils.getOutputStream(socket);

			// Verify that the stream exist
			Assertions.assertNotNull(stream, "Output stream should exist but wasn't");

			// Assert no exception when writing
			Assertions.assertDoesNotThrow(() -> {
				// Write to the client
				int bytes = OutputStreamUtils.writeOutputStream(stream, SERVER_TO_CLIENT_STRING);

				// Calculate the bytes sent to the client
				byte[] data = SERVER_TO_CLIENT_STRING.getBytes(StandardCharsets.UTF_8);

				// Verify the bytes sent to the client
				Assertions.assertEquals(data.length, bytes, "Server write an unexpected number of bytes");
			});

			// Attempt to close the output stream
			boolean closeStream = OutputStreamUtils.closeOutputStream(stream);

			// Verify that the output stream was closed
			Assertions.assertTrue(closeStream, "Server-side client socket not closed");

			// Close the server-side client socket
			boolean closed = ClientSocketUtils.closeConnection(socket);

			// Assert it closed successfully
			Assertions.assertTrue(closed, "Server-side client socket not closed");
		});

		// Start the client thread to read data from the server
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

			// Assert no exception when reading
			Assertions.assertDoesNotThrow(() -> {
				// Read the bytes sent by the server
				String data = InputStreamUtils.readInputStream(stream);

				// Verify that the data is not null
				Assertions.assertNotNull(data, "Read in data should not be null");

				// Verify the correct byte was received
				Assertions.assertEquals(SERVER_TO_CLIENT_STRING, data, "Client read an unexpected string");
			});

			// Close the client socket
			boolean closed = ClientSocketUtils.closeConnection(socket);

			// Assert it closed successfully
			Assertions.assertTrue(closed, "Client socket not closed");

			// Signal that read is complete
			latch.countDown();
		});

		// Start both threads
		serverThread.start();
		clientThread.start();

		// Wait for the latch to ensure client read is complete
		boolean completed = latch.await(2000, TimeUnit.MILLISECONDS);

		// Assert that the operation completed
		Assertions.assertTrue(completed, "Client did not complete reading from server");
	}
}
