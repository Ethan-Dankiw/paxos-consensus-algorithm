package core.utils.integer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import net.ethandankiw.core.utils.IntegerUtils;

class FromStringTest {

	// Test a valid string that can be parsed into an integer
	@Test
	void testValidString() {
		// Define a valid string to parse
		String validString = "123";

		// Attempt to parse the string into an integer
		Integer result = IntegerUtils.fromString(validString);

		// Assert that the result is not null
		Assertions.assertNotNull(result, "Parsing a valid string should not return null");

		// Assert that the parsed integer is correct
		Assertions.assertEquals(123, result, "The parsed integer should match the expected value");
	}


	// Test a string that contains non-numeric characters
	@Test
	void testInvalidString() {
		// Define an invalid string to parse
		String invalidString = "abc";

		// Attempt to parse the invalid string
		Integer result = IntegerUtils.fromString(invalidString);

		// Assert that the result is null
		Assertions.assertNull(result, "Parsing an invalid string should return null");
	}


	// Test a null input string
	@Test
	void testNullString() {
		// Attempt to parse the null string
		Integer result = IntegerUtils.fromString(null);

		// Assert that the result is null
		Assertions.assertNull(result, "Parsing a null string should return null");
	}


	// Test an empty input string
	@Test
	void testEmptyString() {
		// Define an empty string
		String emptyString = "";

		// Attempt to parse the empty string
		Integer result = IntegerUtils.fromString(emptyString);

		// Assert that the result is null
		Assertions.assertNull(result, "Parsing an empty string should return null");
	}


	// Test a blank input string (contains only whitespace)
	@Test
	void testBlankString() {
		// Define a blank string
		String blankString = "   ";

		// Attempt to parse the blank string
		Integer result = IntegerUtils.fromString(blankString);

		// Assert that the result is null
		Assertions.assertNull(result, "Parsing a blank string should return null");
	}
}