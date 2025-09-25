package core.parser.config;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import net.ethandankiw.core.file.FileReader;
import net.ethandankiw.core.parser.config.ConfigParser;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

/**
 * Test suite for the {@link ConfigParser#init()} method.
 */
class InitTest {

	/**
	 * Tests the successful initialisation of the ConfigParser.
	 * It mocks the FileReader to simulate that the config directory is valid.
	 */
	@Test
	void testInitValid() {
		// Use a try-with-resources block to manage a mock of the FileReader constructor.
		// This intercepts any "new FileReader()" call within this block.
		try (MockedConstruction<FileReader> mockedReader = mockConstruction(FileReader.class, (mock, context) -> {
			// When the setDirectory method is called on the mocked FileReader,
			// we stub it to return true, simulating a successful directory setup.
			when(mock.setDirectory(any(String.class))).thenReturn(true);
		})) {
			// Call the init method. Because of our mock, this will now succeed.
			boolean result = ConfigParser.init();
			// Assert that the initialisation was successful.
			Assertions.assertTrue(result, "Init should succeed when FileReader reports a valid directory.");
		}
	}

	/**
	 * Tests that initialisation fails when the FileReader cannot set the directory.
	 */
	@Test
	void testInitInvalidDirectory() {
		// Mock the FileReader constructor.
		try (MockedConstruction<FileReader> mockedReader = mockConstruction(FileReader.class, (mock, context) -> {
			// Stub the setDirectory method to return false, simulating a failure
			// (e.g., directory not found, not a directory).
			when(mock.setDirectory(any(String.class))).thenReturn(false);
		})) {
			// Call the init method, which will now fail.
			boolean result = ConfigParser.init();
			// Assert that the initialisation failed as expected.
			Assertions.assertFalse(result, "Init should fail when FileReader cannot set the directory.");
		}
	}
}