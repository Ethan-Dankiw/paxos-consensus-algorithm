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
 * Test suite for the {@link ConfigParser#parseNetworkConfig()} method.
 */
class ParseNetworkConfigTest {

	/**
	 * Tests parsing a valid network.config file from the test resources.
	 */
	@Test
	void testParseNetworkConfigValid() {
		try (MockedConstruction<FileReader> mockedReader = mockConstruction(FileReader.class, (mock, context) -> {
			when(mock.setDirectory(anyString())).thenReturn(true);
			when(mock.getFile("network.config")).thenReturn(Path.of("src/test/resources/network.config"));
		})) {
			ConfigParser.init();
			// Call the method to parse the config file.
			Map<String, Map.Entry<String, Integer>> config = ConfigParser.parseNetworkConfig();

			// Assert that the config is not null.
			Assertions.assertNotNull(config, "Config should not be null for a valid file.");

			// Assert the correct number of nodes were parsed from the test file.
			Assertions.assertEquals(3, config.size(), "Should parse three nodes.");

			// Assert the details of a specific node.
			Assertions.assertEquals("testhost", config.get("node1").getKey());
			Assertions.assertEquals(1111, config.get("node1").getValue());
		}
	}

	/**
	 * Tests the parser's behavior when the network config file is missing.
	 * Expects an IllegalArgumentException.
	 */
	@Test
	void testParseNetworkConfigFileNotFound() {
		// Mock the FileReader to return null for the file path, simulating a missing file.
		try (MockedConstruction<FileReader> mockedReader = mockConstruction(FileReader.class, (mock, context) -> {
			when(mock.setDirectory(anyString())).thenReturn(true);
			// Simulate the file not being found.
			when(mock.getFile("network.config")).thenReturn(null);
		})) {
			ConfigParser.init();
			// Assert that an IllegalArgumentException is thrown when the file is not found.
			Assertions.assertThrows(IllegalArgumentException.class, ConfigParser::parseNetworkConfig);
		}
	}
}