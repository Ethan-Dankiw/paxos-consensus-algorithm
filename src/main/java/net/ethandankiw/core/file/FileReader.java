package net.ethandankiw.core.file;

import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FileReader {

	private static final Logger logger = LoggerFactory.getLogger(FileReader.class);

	private @NotNull Path directory;


	public FileReader(@NotNull String directory) throws IllegalArgumentException {
		// Get the current working directory
		String cwdStr = System.getProperty("user.dir");
		Path cwd = Path.of(cwdStr);

		// Locate the directory in the file system
		Path dir = cwd.resolve(directory).normalize();

		// Check if the path exists
		if (!Files.exists(dir)) {
			throw new IllegalArgumentException("Directory does not exist");
		}

		// Check if it is a directory
		if (!Files.isDirectory(dir)) {
			throw new IllegalArgumentException("Path is not a directory");
		}

		// Load the directory
		this.directory = dir;
	}


	public boolean setDirectory(@NotNull String directory) {
		try {
			// Get the current working directory
			String cwdStr = System.getProperty("user.dir");
			Path cwd = Path.of(cwdStr);

			// Locate the directory in the file system
			Path dir = cwd.resolve(directory).normalize();

			// Check if the path exists
			if (!Files.exists(dir)) {
				logger.error("Directory does not exist");
				return false;
			}

			// Check if it is a directory
			if (!Files.isDirectory(dir)) {
				logger.error("Path is not a directory");
				return false;
			}

			// Load the directory
			this.directory = dir;

			// Return a successful assignment
			return true;
		} catch (InvalidPathException ipe) {
			logger.error("Invalid Path", ipe);
			return false;
		}
	}


	public @Nullable Path getFile(@NotNull String fileName) {
		// Check if the directory exists
		if (directory == null) {
			logger.error("Unable to get file as parent directory has not be set");
			return null;
		}

		// Resolve the file relative to the loaded directory
		Path filePath = directory.resolve(fileName);

		// Check if the file exists
		if (!Files.exists(filePath)) {
			logger.error("File does not exist: {}", filePath);
			return null;
		}

		// Optionally, check if it is a regular file
		if (!Files.isRegularFile(filePath)) {
			logger.error("Path is not a regular file: {}", filePath);
			return null;
		}

		return filePath;
	}


	/**
	 * Get the directory the file reader is reading from
	 *
	 * @return relative directory path from project root
	 */
	public @NotNull Path getDirectory() {
		return directory;
	}
}