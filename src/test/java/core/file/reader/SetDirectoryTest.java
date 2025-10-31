package core.file.reader;

import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import net.ethandankiw.core.file.FileReader;

class SetDirectoryTest {

	// Tests that a valid directory can be successfully set.
	@Test
	void testSetDirectoryValid() {
		try (MockedStatic<Files> mockedFiles = Mockito.mockStatic(Files.class)) {
			mockedFiles.when(() -> Files.exists(Mockito.any(Path.class))).thenReturn(true);
			mockedFiles.when(() -> Files.isDirectory(Mockito.any(Path.class))).thenReturn(true);

			FileReader reader = new FileReader();
			boolean result = reader.setDirectory("src/test/resources");
			Assertions.assertTrue(result);
		}
	}


	// Tests that attempting to set a directory that does not exist fails.
	@Test
	void testSetDirectoryNonExistent() {
		try (MockedStatic<Files> mockedFiles = Mockito.mockStatic(Files.class)) {
			mockedFiles.when(() -> Files.exists(Mockito.any(Path.class))).thenReturn(false);

			FileReader reader = new FileReader();
			boolean result = reader.setDirectory("non/existent/directory");
			Assertions.assertFalse(result);
		}
	}


	// Tests that attempting to set a path that is not a directory fails.
	@Test
	void testSetDirectoryNotADirectory() {
		try (MockedStatic<Files> mockedFiles = Mockito.mockStatic(Files.class)) {
			mockedFiles.when(() -> Files.exists(Mockito.any(Path.class))).thenReturn(true);
			mockedFiles.when(() -> Files.isDirectory(Mockito.any(Path.class))).thenReturn(false);

			FileReader reader = new FileReader();
			boolean result = reader.setDirectory("src/test/resources/server.config");
			Assertions.assertFalse(result);
		}
	}


	// Tests that an InvalidPathException is caught and handled correctly.
	@Test
	void testSetDirectoryInvalidPath() {
		try (MockedStatic<Path> mockedPath = Mockito.mockStatic(Path.class)) {
			mockedPath.when(() -> Path.of(Mockito.anyString())).thenThrow(new InvalidPathException("", ""));

			FileReader reader = new FileReader();
			boolean result = reader.setDirectory("src/test/resources");
			Assertions.assertFalse(result);
		}
	}
}