package core.parser.file;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockStatic;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import net.ethandankiw.core.file.FileReader;
import net.ethandankiw.core.parser.file.FileParser;

class ParseFileLinesTest {

	// Directory where test files are located
	private static final String DIRECTORY = "src/test/resources/parser/file";

	// Path to a readable test file
	private static final String READABLE_PATH = "readableFile.txt";

	// Expected content of the readable test file
	private static final List<String> READABLE_CONTENTS = List.of("Hello World", "This is a test file.");

	// FileReader instance used for tests
	private static FileReader reader;


	// Setup FileReader before all tests
	@BeforeAll
	static void setup() {
		reader = new FileReader();

		// Set the directory for the FileReader
		boolean success = reader.setDirectory(DIRECTORY);

		// Assert the directory was successfully set
		Assertions.assertTrue(success, "Unable to store test file directory");
	}


	// Tests parsing a valid file
	@Test
	void testParseFileLinesSuccess() {
		// Get the path to the readable test file
		Path readableFile = reader.getFile(READABLE_PATH);

		// Assert file path is not null
		Assertions.assertNotNull(readableFile, "Readable file should not be null");

		// Parse the file into a list of lines
		List<String> result = FileParser.parseFileLines(readableFile);

		// Normalize line endings for consistent comparison
		List<String> expected = READABLE_CONTENTS.stream().map(line -> line.replaceAll("\r\n", "\n")).toList();
		List<String> actual = result.stream().map(line -> line.replaceAll("\r\n", "\n")).toList();

		// Assert that parsed lines match expected content
		Assertions.assertEquals(expected, actual, "File lines should match expected content");
	}


	// Tests the branch where the path is a directory
	@Test
	void testParseFileLinesDirectory() {
		Path dirPath = Path.of(DIRECTORY);

		// Mock Files static methods to simulate a directory
		try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
			mockedFiles.when(() -> Files.isDirectory(any(Path.class))).thenReturn(true);
			mockedFiles.when(() -> Files.isReadable(any(Path.class))).thenReturn(true);

			// Parsing a directory should return an empty list
			List<String> result = FileParser.parseFileLines(dirPath);
			Assertions.assertTrue(result.isEmpty(), "Directory should return an empty list");
		}
	}


	// Tests the branch where the file exists but is not readable
	@Test
	void testParseFileLinesUnreadable() {
		Path unreadableFile = Path.of(DIRECTORY, "unreadable.txt");

		// Mock Files static methods to simulate unreadable file
		try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
			mockedFiles.when(() -> Files.isDirectory(any(Path.class))).thenReturn(false);
			mockedFiles.when(() -> Files.isReadable(any(Path.class))).thenReturn(false);

			// Parsing an unreadable file should return an empty list
			List<String> result = FileParser.parseFileLines(unreadableFile);
			Assertions.assertTrue(result.isEmpty(), "Unreadable file should return an empty list");
		}
	}


	// Tests the branch where reading the file throws an IOException
	@Test
	void testParseFileLinesIOException() {
		Path exceptionFile = Path.of(DIRECTORY, "exceptionFile.txt");

		// Mock Files static methods to simulate an IOException
		try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
			// Ensure file passes initial checks
			mockedFiles.when(() -> Files.isDirectory(any(Path.class))).thenReturn(false);
			mockedFiles.when(() -> Files.isReadable(any(Path.class))).thenReturn(true);

			// Throw IOException when attempting to read all lines
			mockedFiles.when(() -> Files.readAllLines(any(Path.class)))
					   .thenThrow(new IOException("Simulated IO Exception"));

			// Parsing should return an empty list on exception
			List<String> result = FileParser.parseFileLines(exceptionFile);
			Assertions.assertTrue(result.isEmpty(), "IOException should return empty list");
		}
	}
}
