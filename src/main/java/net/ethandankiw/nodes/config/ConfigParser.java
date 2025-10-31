package net.ethandankiw.nodes.config;

import java.io.File;
import java.nio.file.Path;
import java.util.List;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.ethandankiw.core.file.FileReader;
import net.ethandankiw.core.parser.file.FileParser;

public class ConfigParser {

	// Simple SLF4J Logger
	public static final Logger logger = LoggerFactory.getLogger(ConfigParser.class);

	// Directory where the server config is stored
	private static final String DEFAULT_CONFIG_DIRECTORY = "src/main/resources";

	// Active config directory and reader
	private final @NotNull FileReader reader;


	/**
	 * Initialises the config parser by creating a file reader
	 */
	public ConfigParser() throws IllegalStateException {
		// Create an instance of a file reader
		reader = new FileReader(DEFAULT_CONFIG_DIRECTORY);
	}


	/**
	 * Helper method that reads lines from a configuration file
	 *
	 * @return list of strings that represents lines from the config file, or null if unable to read
	 */
	protected @Nullable List<String> getLines(@NotNull String fileName) {
		// Get the file to read from
		Path filePath = reader.getFile(fileName);

		// If the path is invalid or doesn't exist
		if (filePath == null) {
			String path = reader.getDirectory() + File.separator + fileName;
			logger.error("Path to config file could not be found: {}", path);
			return null;
		}

		// Read lines from the file
		List<String> lines = FileParser.parseFileLines(filePath);

		// If the contents of the file is empty
		if (lines.isEmpty()) {
			logger.error("Contents of config file is empty: {}", filePath);
			return null;
		}

		// Return the lines from the config file
		return lines;

	}

}