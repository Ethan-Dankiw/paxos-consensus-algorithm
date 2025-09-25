package core.parser.config;

import java.nio.file.Path;
import java.util.Map;
import net.ethandankiw.core.file.FileReader;
import net.ethandankiw.core.parser.config.ConfigParser;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import static org.mockito.Mockito.*;

/**
 * Test suite for the {@link ConfigParser#parseServerConfig()} method.
 */
class ParseServerConfigTest {

	/**
	 * Tests parsing a valid server.config file from the test resources.
	 */
	@Test
	void testParseServerConfigValid() {
		try (MockedConstruction<FileReader> mockedReader = mockConstruction(FileReader.class, (mock, context) -> {
			// When a FileReader is created, we stub its methods to use our test files.
			when(mock.setDirectory(anyString())).thenReturn(true);
			when(mock.getFile("server.config")).thenReturn(Path.of("src/test/resources/server.config"));
		})) {
			// Initialise the parser. It will now use our mocked FileReader.
			ConfigParser.init();
			// Call the method to parse the config file.
			Map<String, Map.Entry<String, Integer>> config = ConfigParser.parseServerConfig();

			// Assert that the config is not null.
			Assertions.assertNotNull(config, "Config should not be null for a valid file.");

			// Assert that the config contains one entry.
			Assertions.assertEquals(1, config.size(), "Should parse one connection entry.");

			// Assert the connection details are correct.
			Assertions.assertEquals("testhost", config.get("connection").getKey());
			Assertions.assertEquals(9999, config.get("connection").getValue());
		}
	}

	/**
	 * Tests the parser's behavior when the server config file is missing.
	 * Expects an IllegalArgumentException.
	 */
	@Test
	void testParseServerConfigFileNotFound() {
		// Mock the FileReader to simulate the file not being found.
		try (MockedConstruction<FileReader> mockedReader = mockConstruction(FileReader.class, (mock, context) -> {
			when(mock.setDirectory(anyString())).thenReturn(true);
			// This time, getFile will return null.
			when(mock.getFile("server.config")).thenReturn(null);
		})) {
			ConfigParser.init();
			// Assert that an exception is thrown when the file is missing.
			Assertions.assertThrows(IllegalArgumentException.class, ConfigParser::parseServerConfig);
		}
	}
}