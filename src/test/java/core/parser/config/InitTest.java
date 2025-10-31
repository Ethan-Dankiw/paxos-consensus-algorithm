package core.parser.config;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;

import net.ethandankiw.core.file.FileReader;
import net.ethandankiw.core.parser.config.ConfigParser;

class InitTest {

	// Holds a reference to the mocked FileReader for lifecycle management.
	private MockedConstruction<FileReader> mockedReader;


	@BeforeEach
	void setup() {
		// Reset the ConfigParser to a clean state before each test execution.
		ConfigParser.reset();
	}


	@AfterEach
	void tearDown() {
		// Close the mock after each test to prevent side effects.
		if (mockedReader != null) {
			mockedReader.close();
		}
	}


	@Test
	void testInitValid() {
		// Mock the FileReader to simulate a successful directory assignment.
		mockedReader = mockConstruction(FileReader.class, Mockito.withSettings()
																 .defaultAnswer(Mockito.CALLS_REAL_METHODS), (mock, ctx) -> {
			// Stub the setDirectory method to return true for any string input.
			when(mock.setDirectory(anyString())).thenReturn(true);
		});

		// Attempt to initialize the ConfigParser with a valid directory path.
		boolean isInitialized = ConfigParser.init("src/test/resources");

		// Assert that the initialization was successful.
		Assertions.assertTrue(isInitialized, "Initialization failed because a valid directory was not accepted.");
	}


	@Test
	void testInitDefault() {
		// Mock the FileReader to simulate a successful directory assignment for the default path.
		mockedReader = mockConstruction(FileReader.class, Mockito.withSettings()
																 .defaultAnswer(Mockito.CALLS_REAL_METHODS), (mock, ctx) -> {
			// Stub the setDirectory method to return true for any string input.
			when(mock.setDirectory(anyString())).thenReturn(true);
		});

		// Initialize the ConfigParser using the default constructor.
		boolean isInitialized = ConfigParser.init();

		// Assert that the default initialization was successful.
		Assertions.assertTrue(isInitialized, "Default initialization failed because the default path was not accepted.");
	}


	@Test
	void testInitInvalidDirectory() {
		// Mock the FileReader to simulate a failed directory assignment.
		mockedReader = mockConstruction(FileReader.class, Mockito.withSettings()
																 .defaultAnswer(Mockito.CALLS_REAL_METHODS), (mock, ctx) -> {
			// Stub the setDirectory method to return false.
			when(mock.setDirectory(anyString())).thenReturn(false);
		});

		// Attempt to initialize with an invalid directory path.
		boolean isInitialized = ConfigParser.init("badDir");

		// Assert that the initialization failed as expected.
		Assertions.assertFalse(isInitialized, "Initialization succeeded because an invalid directory was accepted.");
	}


	@Test
	void testInitNullDirectory() {
		// Test initialization with a null directory path.
		boolean isInitialized = ConfigParser.init(null);

		// Assert that initialization fails when a null directory is provided.
		Assertions.assertFalse(isInitialized, "Initialization failed because the provided directory was null.");
	}


	@Test
	void testInitBlankDirectory() {
		// Test initialization with a blank directory string.
		boolean isInitialized = ConfigParser.init("  ");

		// Assert that initialization fails when a blank directory is provided.
		Assertions.assertFalse(isInitialized, "Initialization failed because the provided directory was blank.");
	}
}