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

class ParseServerConfigTest {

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
		// Attempt to parse the server config without initializing the reader.
		Map<String, Map.Entry<String, Integer>> result = ConfigParser.parseServerConfig();
		// Assert that the method returns null, as the reader has not been set up.
		Assertions.assertNull(result, "Could not parse because the FileReader was not initialized.");
	}


	@Test
	void testParseServerConfigLinesIsNull() {
		// Mock the FileReader to simulate failure in finding the config file.
		mockedReader = mockConstruction(FileReader.class, Mockito.withSettings()
																 .defaultAnswer(Mockito.CALLS_REAL_METHODS), (mock, ctx) -> {
			when(mock.setDirectory(anyString())).thenReturn(true);
			// Simulate file not found by returning null.
			when(mock.getFile(anyString())).thenReturn(null);
		});

		// Initialize the parser.
		ConfigParser.init("src\\test\\resources");

		// Attempt to parse the config.
		Map<String, Map.Entry<String, Integer>> result = ConfigParser.parseServerConfig();
		// Assert that parsing failed due to the inability to read lines from the file.
		Assertions.assertNull(result, "Could not parse because the config file lines could not be read.");
	}


	@Test
	void testParseServerConfigLinesIsEmpty() {
		// Mock FileParser to return an empty list of lines.
		mockedParser = mockStatic(FileParser.class, Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
		List<String> emptyList = List.of();
		mockedParser.when(() -> FileParser.parseFileLines(any(Path.class))).thenReturn(emptyList);

		// Initialize the parser.
		ConfigParser.init("src\\test\\resources");

		// Attempt to parse the config.
		Map<String, Map.Entry<String, Integer>> result = ConfigParser.parseServerConfig();
		// Assert that parsing failed because the file is empty.
		Assertions.assertNull(result, "Could not parse because the config file was empty.");
	}


	@Test
	void testParseServerConfigLinesWrongSize() {
		// Mock FileReader to successfully find the file.
		mockedReader = mockConstruction(FileReader.class, Mockito.withSettings()
																 .defaultAnswer(Mockito.CALLS_REAL_METHODS), (mock, ctx) -> {
			when(mock.setDirectory(anyString())).thenReturn(true);
			when(mock.getFile(anyString())).thenReturn(Path.of("src/test/resources/server.config"));
		});
		// Mock FileParser to return a list with an incorrect number of lines.
		mockedParser = mockStatic(FileParser.class, Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
		List<String> oneLine = List.of("host=testhost");
		mockedParser.when(() -> FileParser.parseFileLines(any(Path.class))).thenReturn(oneLine);

		// Initialize the parser.
		ConfigParser.init("src/test/resources");
		// Attempt to parse the config.
		Map<String, Map.Entry<String, Integer>> result = ConfigParser.parseServerConfig();
		// Assert that parsing failed because the server config must have exactly 2 lines.
		Assertions.assertNull(result, "Could not parse because server config did not have exactly 2 lines.");
	}


	@Test
	void testParseServerConfigMapSizeInvalid() {
		// Mock FileReader to successfully find the file.
		mockedReader = mockConstruction(FileReader.class, Mockito.withSettings()
																 .defaultAnswer(Mockito.CALLS_REAL_METHODS), (mock, ctx) -> {
			when(mock.setDirectory(anyString())).thenReturn(true);
			when(mock.getFile(anyString())).thenReturn(Path.of("src/test/resources/server.config"));
		});
		// Mock FileParser to return a list with the correct number of lines.
		mockedParser = mockStatic(FileParser.class, Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
		List<String> twoLines = List.of("host=testhost", "port=9999");
		mockedParser.when(() -> FileParser.parseFileLines(any(Path.class))).thenReturn(twoLines);
		// Mock MapUtils to return a map with an incorrect number of entries.
		mockedMapUtils = mockStatic(MapUtils.class, Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
		Map<String, String> oneEntryMap = Map.of("host", "testhost");
		mockedMapUtils.when(() -> MapUtils.splitLines(anyList(), anyString())).thenReturn(oneEntryMap);

		// Initialize the parser.
		ConfigParser.init("src/test/resources");
		// Attempt to parse the config.
		Map<String, Map.Entry<String, Integer>> result = ConfigParser.parseServerConfig();
		// Assert that parsing failed because the parsed map must have exactly 2 entries.
		Assertions.assertNull(result, "Could not parse because the parsed map did not have exactly 2 entries.");
	}


	@Test
	void testParseServerConfigMissingHost() {
		// Mock FileReader to successfully find the file.
		mockedReader = mockConstruction(FileReader.class, Mockito.withSettings()
																 .defaultAnswer(Mockito.CALLS_REAL_METHODS), (mock, ctx) -> {
			when(mock.setDirectory(anyString())).thenReturn(true);
			when(mock.getFile(anyString())).thenReturn(Path.of("src/test/resources/network.config"));
		});

		// Mock FileParser to return a valid number of lines.
		mockedParser = mockStatic(FileParser.class, Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
		List<String> lines = List.of("host=test", "port=2222");
		mockedParser.when(() -> FileParser.parseFileLines(any(Path.class))).thenReturn(lines);

		// Mock MapUtils to return a map where the host value is null.
		mockedMapUtils = mockStatic(MapUtils.class, Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
		Map<String, String> mapWithNullHost = new HashMap<>();
		mapWithNullHost.put("host", null);
		mapWithNullHost.put("port", "2222");
		mockedMapUtils.when(() -> MapUtils.splitLines(anyList(), anyString())).thenReturn(mapWithNullHost);

		// Initialize the parser.
		ConfigParser.init("src/test/resources");

		// Attempt to parse the config.
		Map<String, Map.Entry<String, Integer>> result = ConfigParser.parseServerConfig();
		// Assert that parsing failed because the host value is missing.
		Assertions.assertNull(result, "Could not parse because the host was missing from the config.");
	}


	@Test
	void testParseServerConfigMissingPort() {
		// Mock FileReader to successfully find the file.
		mockedReader = mockConstruction(FileReader.class, Mockito.withSettings()
																 .defaultAnswer(Mockito.CALLS_REAL_METHODS), (mock, ctx) -> {
			when(mock.setDirectory(anyString())).thenReturn(true);
			when(mock.getFile(anyString())).thenReturn(Path.of("src/test/resources/network.config"));
		});

		// Mock FileParser to return a valid number of lines.
		mockedParser = mockStatic(FileParser.class, Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
		List<String> lines = List.of("host=test", "port=2222");
		mockedParser.when(() -> FileParser.parseFileLines(any(Path.class))).thenReturn(lines);

		// Mock MapUtils to return a map where the port value is null.
		mockedMapUtils = mockStatic(MapUtils.class, Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
		Map<String, String> mapWithNullPort = new HashMap<>();
		mapWithNullPort.put("host", "test");
		mapWithNullPort.put("port", null);
		mockedMapUtils.when(() -> MapUtils.splitLines(anyList(), anyString())).thenReturn(mapWithNullPort);

		// Initialize the parser.
		ConfigParser.init("src/test/resources");

		// Attempt to parse the config.
		Map<String, Map.Entry<String, Integer>> result = ConfigParser.parseServerConfig();
		// Assert that parsing failed because the port value is missing.
		Assertions.assertNull(result, "Could not parse because the port was missing from the config.");
	}


	@Test
	void testParseServerConfigValid() {
		// Mock FileReader for a successful file read.
		mockedReader = mockConstruction(FileReader.class, Mockito.withSettings()
																 .defaultAnswer(Mockito.CALLS_REAL_METHODS), (mock, ctx) -> {
			when(mock.setDirectory(anyString())).thenReturn(true);
			when(mock.getFile(anyString())).thenReturn(Path.of("src/test/resources/server.config"));
		});
		// Mock FileParser to return a valid set of config lines.
		mockedParser = mockStatic(FileParser.class, Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
		List<String> validLines = List.of("host=testhost", "port=9999");
		mockedParser.when(() -> FileParser.parseFileLines(any(Path.class))).thenReturn(validLines);

		// Initialize the parser.
		ConfigParser.init("src/test/resources");
		// Parse the server config.
		Map<String, Map.Entry<String, Integer>> config = ConfigParser.parseServerConfig();

		// Assert that the config was parsed successfully.
		Assertions.assertNotNull(config, "Parsing failed for a valid server configuration.");

		// Get the connection information from the server config (host + port)
		Map.Entry<String, Integer> connection = config.get("connection");

		// Define the expected host from the server config
		String expectedHost = "testhost";
		// Define the actual host that was parsed
		String actualHost = connection.getKey();
		// Assert that the parsed host matches the expected host
		Assertions.assertEquals(expectedHost, actualHost,
				"Could not parse because host was " + actualHost + " but should have been " + expectedHost);

		// Define the expected port from the server config
		int expectedPort = 9999;
		// Define the actual port that was parsed
		int actualPort = connection.getValue();
		// Assert that the parsed port matches the expected port
		Assertions.assertEquals(expectedPort, actualPort,
				"Could not parse because port was " + actualPort + " but should have been " + expectedPort);
	}
}