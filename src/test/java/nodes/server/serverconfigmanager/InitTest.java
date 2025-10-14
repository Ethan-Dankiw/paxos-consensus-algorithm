package nodes.server.serverconfigmanager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.AbstractMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import net.ethandankiw.core.parser.config.ConfigParser;
import net.ethandankiw.core.utils.MapUtils;
import net.ethandankiw.nodes.server.ServerConfigManager;

class InitTest {

	private final ByteArrayOutputStream errContent = new ByteArrayOutputStream();
	private final PrintStream originalErr = System.err;

	private MockedStatic<ConfigParser> configParserMock;
	private MockedStatic<MapUtils> mapUtilsMock;

	// Define the server connection (host + port)
	private Map.Entry<String, Integer> serverConnection;

	// Define valid network and server configs
	private Map<String, Map.Entry<String, Integer>> serverConfig;
	private Map<String, Map.Entry<String, Integer>> networkConfig;


	@BeforeEach
	void setUp() {
		// Define the host and port for the server
		serverConnection = Map.entry("localhost", 8080);

		// Create the server config
		serverConfig = Collections.singletonMap("connection", serverConnection);

		// Define the host's and port's for 3 nodes in the network
		Map.Entry<String, Integer> node1 = Map.entry("localhost", 8081);
		Map.Entry<String, Integer> node2 = Map.entry("localhost", 8082);
		Map.Entry<String, Integer> node3 = Map.entry("localhost", 8083);

		// Create the network config
		networkConfig = new HashMap<>();
		networkConfig.put("node1", node1);
		networkConfig.put("node2", node2);
		networkConfig.put("node3", node3);

		System.setErr(new PrintStream(errContent));
		configParserMock = mockStatic(ConfigParser.class, Mockito.withSettings()
				.defaultAnswer(Mockito.CALLS_REAL_METHODS));
		mapUtilsMock = mockStatic(MapUtils.class, Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
	}


	@AfterEach
	void tearDown() {
		System.setErr(originalErr);
		configParserMock.close();
		mapUtilsMock.close();
	}


	@Test
	void testInit_success() {
		when(ConfigParser.init()).thenReturn(true);
		when(ConfigParser.parseServerConfig()).thenReturn(serverConfig);
		when(ConfigParser.parseNetworkConfig()).thenReturn(networkConfig);

		// Act
		boolean result = ServerConfigManager.init();

		// Assert
		assertTrue(result);
		assertTrue(errContent.toString().contains(String.format("Expecting %d nodes to connect", networkConfig.size())));
	}


	@Test
	void testInit_configParserInitFails() {
		// Arrange
		when(ConfigParser.init()).thenReturn(false);

		// Act
		boolean result = ServerConfigManager.init();

		// Assert
		assertFalse(result);
		assertTrue(errContent.toString()
				.contains("Unable to initialise the file reader for parsing configuration files"));
	}


	@Test
	void testInit_serverConfigIsNull() {
		// Arrange
		when(ConfigParser.init()).thenReturn(true);
		when(ConfigParser.parseServerConfig()).thenReturn(null);

		// Act
		boolean result = ServerConfigManager.init();

		// Assert
		assertFalse(result);
		assertTrue(errContent.toString().contains("Unable to initialise the server config"));
	}


	@Test
	void testInit_networkConfigIsNull() {
		// Arrange
		when(ConfigParser.init()).thenReturn(true);
		when(ConfigParser.parseNetworkConfig()).thenReturn(null);

		// Act
		boolean result = ServerConfigManager.init();

		// Assert
		assertFalse(result);
		assertTrue(errContent.toString().contains("Unable to initialise the network config"));
	}


	@Test
	void testInit_networkConfigIsTooSmall() {
		// Clear the network config
		networkConfig.clear();
		networkConfig.put("node1", Map.entry("localhost", 8081));

		// Arrange
		when(ConfigParser.init()).thenReturn(true);
		when(ConfigParser.parseNetworkConfig()).thenReturn(networkConfig);

		// Act
		boolean result = ServerConfigManager.init();

		// Assert
		assertFalse(result);
		assertTrue(errContent.toString().contains("Not enough nodes present in the network to form a communication channel"));
	}


	@Test
	void testInit_hostIsNull() {
		// Define a bad server config where the host does not exist
		Map<String, String> badConnectionInfo = new HashMap<>();
		badConnectionInfo.put(null, "localhost");
		badConnectionInfo.put("port", "8080");

		when(ConfigParser.init()).thenReturn(true);
		when(MapUtils.splitLines(anyList(), anyString())).thenReturn(badConnectionInfo);

		// Act
		boolean result = ServerConfigManager.init();

		// Assert
		assertFalse(result);
		assertTrue(errContent.toString().contains("Server HOST does not exist on the config"));
	}


	@Test
	void testInit_portIsNull() {
		// Define a bad server config where the host does not exist
		Map<String, String> badConnectionInfo = new HashMap<>();
		badConnectionInfo.put("host", "localhost");
		badConnectionInfo.put("port", null);

		when(ConfigParser.init()).thenReturn(true);
		when(MapUtils.splitLines(anyList(), anyString())).thenReturn(badConnectionInfo);

		// Act
		boolean result = ServerConfigManager.init();

		// Assert
		assertFalse(result);
		assertTrue(errContent.toString().contains("Server PORT does not exist on the config"));
	}
}