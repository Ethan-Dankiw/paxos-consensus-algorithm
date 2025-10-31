package core.file.reader;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import net.ethandankiw.core.file.FileReader;

class GetFileTest {

	private FileReader reader;


	// Set up a FileReader instance with a mocked directory before each test.
	@BeforeEach
	void setup() {
		try (MockedStatic<Files> mockedFiles = Mockito.mockStatic(Files.class)) {
			mockedFiles.when(() -> Files.exists(Mockito.any(Path.class))).thenReturn(true);
			mockedFiles.when(() -> Files.isDirectory(Mockito.any(Path.class))).thenReturn(true);

			reader = new FileReader();
			reader.setDirectory("src/test/resources");
		}
	}


	// Tests that a valid file can be retrieved successfully.
	@Test
	void testGetFileValid() {
		try (MockedStatic<Files> mockedFiles = Mockito.mockStatic(Files.class)) {
			mockedFiles.when(() -> Files.exists(Mockito.any(Path.class))).thenReturn(true);
			mockedFiles.when(() -> Files.isRegularFile(Mockito.any(Path.class))).thenReturn(true);

			Path result = reader.getFile("server.config");
			Assertions.assertNotNull(result);
		}
	}


	// Tests that attempting to get a file before setting the directory fails.
	@Test
	void testGetFileDirectoryNotSet() {
		FileReader newReader = new FileReader();
		Path result = newReader.getFile("server.config");
		Assertions.assertNull(result);
	}


	// Tests that attempting to get a non-existent file fails.
	@Test
	void testGetFileNonExistent() {
		try (MockedStatic<Files> mockedFiles = Mockito.mockStatic(Files.class)) {
			mockedFiles.when(() -> Files.exists(Mockito.any(Path.class))).thenReturn(false);

			Path result = reader.getFile("nonexistent.config");
			Assertions.assertNull(result);
		}
	}


	// Tests that attempting to get a path that is not a regular file fails.
	@Test
	void testGetFileNotAFile() {
		try (MockedStatic<Files> mockedFiles = Mockito.mockStatic(Files.class)) {
			mockedFiles.when(() -> Files.exists(Mockito.any(Path.class))).thenReturn(true);
			mockedFiles.when(() -> Files.isRegularFile(Mockito.any(Path.class))).thenReturn(false);

			Path result = reader.getFile("parser");
			Assertions.assertNull(result);
		}
	}
}