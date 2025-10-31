package nodes.server.serverconfigmanager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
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
import net.ethandankiw.nodes.server.ServerConfigManagerOld;

class GetServerConfigValueTest {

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
	void testGetServerConfigValue_ValidConfig() {
		// Arrange
		when(ConfigParser.init()).thenReturn(true);
		when(ConfigParser.parseServerConfig()).thenReturn(serverConfig);
		when(ConfigParser.parseNetworkConfig()).thenReturn(networkConfig);

		// Act
		boolean result = ServerConfigManagerOld.init();

		// Assert
		assertTrue(result);

		// Get the connection info for the server connection
		Map.Entry<String, Integer> serverConnection = ServerConfigManagerOld.getServerConnectionInfo("connection");
		assertNotNull(serverConnection);
		assertFalse(errContent.toString()
							  .contains("Unable to get value from the server config, as the config does not exist"));
		assertEquals("localhost", serverConnection.getKey());
		assertEquals(8080, serverConnection.getValue());
	}


	@Test
	void testGetServerConfigValue_NullConfig() {
		// Arrange
		when(ConfigParser.init()).thenReturn(true);
		when(ConfigParser.parseServerConfig()).thenReturn(null);
		when(ConfigParser.parseNetworkConfig()).thenReturn(networkConfig);

		// Act
		boolean result = ServerConfigManagerOld.init();

		// Assert
		assertFalse(result);
		assertNull(ServerConfigManagerOld.getServerConnectionInfo("connection"));
		assertTrue(errContent.toString()
							 .contains("Unable to get value from the server config, as the config does not exist"));
	}
}
