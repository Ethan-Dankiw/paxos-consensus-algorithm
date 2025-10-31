package core.parser.config;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import net.ethandankiw.core.file.FileReader;
import net.ethandankiw.core.parser.config.ConfigParser;
import net.ethandankiw.core.parser.file.FileParser;
import net.ethandankiw.core.utils.MapUtils;

class ParseNetworkConfigTest {

	// Mocks for dependencies to isolate the class under test.
	private MockedConstruction<FileReader> mockedReader;
	private MockedStatic<FileParser> mockedParser;
	private MockedStatic<MapUtils> mockedMapUtils;


	@BeforeEach
	void setup() {
		// Reset the static state of ConfigParser before each test.
		ConfigParser.reset();
	}


	@AfterEach
	void tearDown() {
		// Clean up mocks after each test to ensure test isolation.
		if (mockedReader != null)
			mockedReader.close();
		if (mockedParser != null)
			mockedParser.close();
		if (mockedMapUtils != null)
			mockedMapUtils.close();
	}


	@Test
	void testParseServerConfigReaderNotInitialized() {
		// Attempt to parse the network config without initializing the reader.
		Map<String, Map.Entry<String, Integer>> result = ConfigParser.parseNetworkConfig();

		// Assert that the method returns null, as the reader has not been set up.
		Assertions.assertNull(result, "Could not parse because the FileReader was not initialized.");
	}


	@Test
	void testParseNetworkConfigLinesIsNull() {
		// Mock the FileReader to simulate failure in finding the config file.
		mockedReader = mockConstruction(FileReader.class, (mock, ctx) -> {
			// Simulate successful directory setting.
			when(mock.setDirectory(anyString())).thenReturn(true);
			// Simulate file not found by returning null.
			when(mock.getFile(anyString())).thenReturn(null);
		});

		// Initialize the parser.
		ConfigParser.init("src\\test\\resources");

		// Attempt to parse the config.
		Map<String, Map.Entry<String, Integer>> result = ConfigParser.parseNetworkConfig();
		// Assert that the parsing failed due to the inability to read lines from the file.
		Assertions.assertNull(result, "Could not parse because the config file lines could not be read.");
	}


	@Test
	void testParseNetworkConfigLinesTooFew() {
		// Mock the FileReader to successfully locate the config file.
		mockedReader = mockConstruction(FileReader.class, (mock, ctx) -> {
			when(mock.setDirectory(anyString())).thenReturn(true);
			when(mock.getFile(anyString())).thenReturn(Path.of("src/test/resources/network.config"));
		});

		// Mock FileParser to return an insufficient number of lines.
		mockedParser = mockStatic(FileParser.class);
		List<String> fewLines = List.of("node1_host=test", "node1_port=1111");
		mockedParser.when(() -> FileParser.parseFileLines(any(Path.class))).thenReturn(fewLines);

		// Initialize the parser.
		ConfigParser.init("src/test/resources");

		// Attempt to parse the config.
		Map<String, Map.Entry<String, Integer>> result = ConfigParser.parseNetworkConfig();
		// Assert that parsing failed because the network config requires at least 4 lines.
		Assertions.assertNull(result, "Could not parse because the file had fewer than 4 lines.");
	}


	@Test
	void testParseNetworkConfigConfigSizeTooSmall() {
		// Mock FileReader to successfully find the file.
		mockedReader = mockConstruction(FileReader.class, Mockito.withSettings()
																 .defaultAnswer(Mockito.CALLS_REAL_METHODS), (mock, ctx) -> {
			when(mock.setDirectory(anyString())).thenReturn(true);
			when(mock.getFile(anyString())).thenReturn(Path.of("src/test/resources/network.config"));
		});

		// Mock FileParser to return a valid number of lines.
		mockedParser = mockStatic(FileParser.class, Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
		List<String> correctLines = List.of("node1_host=test", "node1_port=1111", "node2_host=test", "node2_port=2222");
		mockedParser.when(() -> FileParser.parseFileLines(any(Path.class))).thenReturn(correctLines);

		// Mock MapUtils to return a map with too few entries.
		mockedMapUtils = mockStatic(MapUtils.class, Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
		Map<String, String> smallMap = Map.of("node1_host", "test", "node1_port", "1111");
		mockedMapUtils.when(() -> MapUtils.splitLines(anyList(), anyString())).thenReturn(smallMap);

		// Initialize the parser.
		ConfigParser.init("src/test/resources");

		// Attempt to parse the config.
		Map<String, Map.Entry<String, Integer>> result = ConfigParser.parseNetworkConfig();
		// Assert that parsing failed due to the parsed map having fewer than 4 entries.
		Assertions.assertNull(result, "Could not parse because the config map had fewer than 4 entries.");
	}


	@Test
	void testParseNetworkConfigOddNumberOfValues() {
		// Mock FileReader to successfully find the file.
		mockedReader = mockConstruction(FileReader.class, Mockito.withSettings()
																 .defaultAnswer(Mockito.CALLS_REAL_METHODS), (mock, ctx) -> {
			when(mock.setDirectory(anyString())).thenReturn(true);
			when(mock.getFile(anyString())).thenReturn(Path.of("src/test/resources/network.config"));
		});

		// Mock FileParser to return a valid list of lines.
		mockedParser = mockStatic(FileParser.class, Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
		List<String> lines = List.of("node1_host=test", "node1_port=1111", "node2_host=test", "node3_port=2222");
		mockedParser.when(() -> FileParser.parseFileLines(any(Path.class))).thenReturn(lines);

		// Mock MapUtils to return a map with an odd number of entries.
		mockedMapUtils = mockStatic(MapUtils.class, Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
		Map<String, String> oddMap = Map.of("node1_host", "test", "node1_port", "1111", "node2_host", "test", "node2_port", "2222", "node3_host", "test");
		mockedMapUtils.when(() -> MapUtils.splitLines(anyList(), anyString())).thenReturn(oddMap);

		// Initialize the parser.
		ConfigParser.init("src/test/resources");

		// Attempt to parse the config.
		Map<String, Map.Entry<String, Integer>> result = ConfigParser.parseNetworkConfig();
		// Assert that parsing failed because an odd number of entries indicates a host/port mismatch.
		Assertions.assertNull(result, "Could not parse because of an odd number of config entries, expected an even number.");
	}


	@Test
	void testParseNetworkConfigMissingHost() {
		// Mock FileReader to successfully find the file.
		mockedReader = mockConstruction(FileReader.class, Mockito.withSettings()
																 .defaultAnswer(Mockito.CALLS_REAL_METHODS), (mock, ctx) -> {
			when(mock.setDirectory(anyString())).thenReturn(true);
			when(mock.getFile(anyString())).thenReturn(Path.of("src/test/resources/network.config"));
		});

		// Mock FileParser to return a valid number of lines.
		mockedParser = mockStatic(FileParser.class, Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
		List<String> lines = List.of("node1_host=test", "node1_port=1111", "node2_host=test", "node2_port=2222");
		mockedParser.when(() -> FileParser.parseFileLines(any(Path.class))).thenReturn(lines);

		// Mock MapUtils to return a map where a host value is null.
		mockedMapUtils = mockStatic(MapUtils.class, Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
		Map<String, String> mapWithMissingHost = new HashMap<>();
		mapWithMissingHost.put("node1_host", "test1");
		mapWithMissingHost.put("node1_port", "1111");
		mapWithMissingHost.put("node2_host", null); // Simulate missing host.
		mapWithMissingHost.put("node2_port", "2222");
		mockedMapUtils.when(() -> MapUtils.splitLines(anyList(), anyString())).thenReturn(mapWithMissingHost);

		// Initialize the parser.
		ConfigParser.init("src/test/resources");

		// Attempt to parse the config.
		Map<String, Map.Entry<String, Integer>> result = ConfigParser.parseNetworkConfig();
		// Assert that parsing failed because a node's host was missing.
		Assertions.assertNull(result, "Could not parse because a node was missing its host value.");
	}


	@Test
	void testParseNetworkConfigMissingPort() {
		// Mock FileReader to successfully find the file.
		mockedReader = mockConstruction(FileReader.class, Mockito.withSettings()
																 .defaultAnswer(Mockito.CALLS_REAL_METHODS), (mock, ctx) -> {
			when(mock.setDirectory(anyString())).thenReturn(true);
			when(mock.getFile(anyString())).thenReturn(Path.of("src/test/resources/network.config"));
		});

		// Mock FileParser to return a valid number of lines.
		mockedParser = mockStatic(FileParser.class, Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
		List<String> lines = List.of("node1_host=test", "node1_port=1111", "node2_host=test", "node2_port=2222");
		mockedParser.when(() -> FileParser.parseFileLines(any(Path.class))).thenReturn(lines);

		// Mock MapUtils to return a map where a port is invalid, causing IntegerUtils to return null.
		mockedMapUtils = mockStatic(MapUtils.class, Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
		Map<String, String> mapWithInvalidPort = Map.of("node1_host", "test1", "node1_port", "1111", "node2_host", "test2", "node2_port", "invalid");
		mockedMapUtils.when(() -> MapUtils.splitLines(anyList(), anyString())).thenReturn(mapWithInvalidPort);

		// Initialize the parser.
		ConfigParser.init("src/test/resources");

		// Attempt to parse the config.
		Map<String, Map.Entry<String, Integer>> result = ConfigParser.parseNetworkConfig();
		// Assert that parsing failed because a node's port was missing or invalid.
		Assertions.assertNull(result, "Could not parse because a node was missing its port value.");
	}


	@Test
	void testParseNetworkConfigValid() {
		// Mock FileReader for a successful file read.
		mockedReader = mockConstruction(FileReader.class, Mockito.withSettings()
																 .defaultAnswer(Mockito.CALLS_REAL_METHODS), (mock, ctx) -> {
			when(mock.setDirectory(anyString())).thenReturn(true);
			when(mock.getFile(anyString())).thenReturn(Path.of("src/test/resources/network.config"));
		});

		// Mock FileParser to return a valid set of config lines.
		mockedParser = mockStatic(FileParser.class, Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
		List<String> validLines = List.of("node1_host=testhost", "node1_port=1111", "node2_host=testhost2", "node2_port=2222", "node3_host=testhost3", "node3_port=3333");
		mockedParser.when(() -> FileParser.parseFileLines(any(Path.class))).thenReturn(validLines);

		// Initialize the parser.
		ConfigParser.init("src/test/resources");

		// Parse the network config.
		Map<String, Map.Entry<String, Integer>> config = ConfigParser.parseNetworkConfig();

		// Assert that the config was parsed successfully.
		Assertions.assertNotNull(config, "Parsing failed for a valid configuration.");

		// Define the expected number of nodes.
		int expectedNodeCount = 3;
		// Get the actual number of parsed nodes.
		int actualNodeCount = config.size();
		// Assert that the correct number of nodes were parsed.
		Assertions.assertEquals(expectedNodeCount, actualNodeCount,
				"Could not parse because the number of nodes was " + actualNodeCount + " but should have been "
						+ expectedNodeCount);

		// Get the details for node1.
		Map.Entry<String, Integer> node1 = config.get("node1");
		// Define the expected host for node1.
		String expectedHost = "testhost";
		// Get the actual parsed host for node1.
		String actualHost = node1.getKey();
		// Assert that the parsed host matches the expected host.
		Assertions.assertEquals(expectedHost, actualHost,
				"Could not parse because the host for node1 was " + actualHost + " but should have been "
						+ expectedHost);

		// Define the expected port for node1.
		int expectedPort = 1111;
		// Get the actual parsed port for node1.
		int actualPort = node1.getValue();
		// Assert that the parsed port matches the expected port.
		Assertions.assertEquals(expectedPort, actualPort,
				"Could not parse because the port for node1 was " + actualPort + " but should have been "
						+ expectedPort);
	}
}