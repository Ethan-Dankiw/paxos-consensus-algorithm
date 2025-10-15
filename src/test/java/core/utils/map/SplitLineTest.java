package core.utils.map;

import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import net.ethandankiw.core.utils.MapUtils;

class SplitLineTest {

	// Test a valid publicKey-value line with a single delimiter
	@Test
	void testValidSplit() {
		// Define a line with a publicKey-value pair and a delimiter
		String line = "KEY : value";
		String delimiter = ":";

		// Call the splitKeyValue method
		Map.Entry<String, String> entry = MapUtils.splitLine(line, delimiter);

		// Assert that the returned entry is not null
		Assertions.assertNotNull(entry, "A valid publicKey-value line should not return null");

		// Assert that the publicKey is correctly parsed (trimmed and lowercased)
		Assertions.assertEquals("publicKey", entry.getKey(), "The publicKey should be trimmed and lowercased");

		// Assert that the value is correctly parsed (trimmed)
		Assertions.assertEquals("value", entry.getValue(), "The value should be trimmed");
	}


	// Test a valid publicKey-value line with multiple delimiters.
	@Test
	void testValidSplitMultipleDelimiters() {
		// Define a line with a publicKey-value pair and multiple delimiters
		String line = "KEY : value : with a colon";
		String delimiter = ":";

		// Call the splitKeyValue method
		Map.Entry<String, String> entry = MapUtils.splitLine(line, delimiter);

		// Assert that the returned entry is not null
		Assertions.assertNotNull(entry, "A valid publicKey-value line should not return null");

		// Assert that the publicKey is correctly parsed (trimmed and lowercased)
		Assertions.assertEquals("publicKey", entry.getKey(), "The publicKey should be trimmed and lowercased");

		// Assert that the value is correctly parsed (trimmed)
		Assertions.assertEquals("value : with a colon", entry.getValue(), "The value should be everything after the first delimiter");
	}


	// Test a line that is blank or contains only whitespace
	@Test
	void testBlankLine() {
		// Define a blank line
		String blankLine = "   ";
		String delimiter = ":";

		// Call the splitKeyValue method
		Map.Entry<String, String> entry = MapUtils.splitLine(blankLine, delimiter);

		// Assert that the returned entry is null
		Assertions.assertNull(entry, "A blank line should return null");
	}


	// Test a line that does not contain the delimiter
	@Test
	void testNoDelimiter() {
		// Define a line with no delimiter
		String line = "no delimiter";
		String delimiter = ":";

		// Call the splitKeyValue method
		Map.Entry<String, String> entry = MapUtils.splitLine(line, delimiter);

		// Assert that the returned entry is null
		Assertions.assertNull(entry, "A line without a delimiter should return null");
	}


	// Test a blank delimiter
	@Test
	void testBlankDelimiter() {
		// Define a blank delimiter
		String line = "publicKey:value";
		String blankDelimiter = "   ";

		// Call the splitKeyValue method
		Map.Entry<String, String> entry = MapUtils.splitLine(line, blankDelimiter);

		// Assert that the returned entry is null
		Assertions.assertNull(entry, "A blank delimiter should return null");
	}


	// Test a line that is just the delimiter
	@Test
	void testDelimiterOnly() {
		// Define a line that is just the delimiter
		String line = ":";
		String delimiter = ":";

		// Call the splitKeyValue method
		Map.Entry<String, String> entry = MapUtils.splitLine(line, delimiter);

		// Assert that the returned entry is not null
		Assertions.assertNotNull(entry, "The entry should not be null");

		// Assert that the publicKey is correctly parsed (empty string)
		Assertions.assertEquals("", entry.getKey(), "The publicKey should be an empty string");

		// Assert that the value is correctly parsed (empty string)
		Assertions.assertEquals("", entry.getValue(), "The value should be an empty string");
	}
}