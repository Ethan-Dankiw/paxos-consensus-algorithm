package core.parser.file;

import static org.mockito.Mockito.mockStatic;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import net.ethandankiw.core.file.FileReader;
import net.ethandankiw.core.parser.file.FileParser;

class ParseFileTest {

	// Defines the directory where test files are located.
	private static final String DIRECTORY = "src/test/resources/parser/file";

	// Defines the path to a readable test file.
	private static final String READABLE_PATH = "readableFile.txt";

	// Defines the expected contents of the readable file.
	private static final String READABLE_CONTENTS = "Hello World\r\nThis is a test file.";

	// Initializes a FileReader instance.
	private static FileReader reader;


	// Sets up the FileReader before any tests are run.
	@BeforeAll
	static void setup() {
		// Create a new FileReader to read test files.
		reader = new FileReader();

		// Set the directory for the FileReader.
		boolean success = reader.setDirectory(DIRECTORY);

		// Assert that the directory was set successfully.
		Assertions.assertTrue(success, "Unable to store test file directory");
	}


	// Tests the parsing of a readable file into a single string.
	@Test
	void testParseFileSuccess() {
		// Get the path to the readable test file.
		Path readableFile = reader.getFile(READABLE_PATH);

		// Assert that the file path is not null.
		Assertions.assertNotNull(readableFile, "Readable file should not be null");

		// Parse the file into a single string.
		String result = FileParser.parseFile(readableFile);

		// Assert that the result is not null.
		Assertions.assertNotNull(result, "File content should not be null");

		// Normalize line endings for consistent comparison.
		String expected = READABLE_CONTENTS.replaceAll("\r\n", "\n");
		String actual = result.replaceAll("\r\n", "\n");

		// Assert that the parsed content matches the expected content.
		Assertions.assertEquals(expected, actual, "File content should match expected content");
	}


	// Tests parsing a file that is not readable.
	@Test
	void testParseFileNonReadable() {
		// Get the path to a directory, which is not a readable file.
		Path unreadableDirectory = Paths.get(DIRECTORY);

		// Assert that the path is not null.
		Assertions.assertNotNull(unreadableDirectory, "Non-readable directory should not be null");

		// Parse the file.
		String result = FileParser.parseFile(unreadableDirectory);

		// Assert that the result is null for a non-readable file.
		Assertions.assertNull(result, "Non-readable file should return null");
	}


	// Tests the handling of an IOException during file parsing.
	@Test
	void testParseFileIOException() {
		// Get the path to a readable file.
		Path readableFile = reader.getFile(READABLE_PATH);

		// Assert that the file path is not null.
		Assertions.assertNotNull(readableFile, "Readable file should not be null");

		// Mock the Files class to throw an IOException.
		try(MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
			// Stub the isReadable method to return true to bypass initial checks.
			mockedFiles.when(() -> Files.isReadable(readableFile))
					.thenReturn(true);
			// Stub the isDirectory method to return false.
			mockedFiles.when(() -> Files.isDirectory(readableFile))
					.thenReturn(false);

			// Stub the readString method to throw an IOException.
			mockedFiles.when(() -> Files.readString(readableFile))
					.thenThrow(new IOException("Simulated IO Exception"));

			// Parse the file.
			String result = FileParser.parseFile(readableFile);

			// Assert that the result is null when an IOException occurs.
			Assertions.assertNull(result, "IOException should return null");
		}
	}
}