package core.utils.uuid;

import java.util.UUID;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import net.ethandankiw.core.utils.UuidUtils;

class GenerateTest {

	@Test
	void testGenerateNotNull() {
		UUID u = UuidUtils.generate();
		Assertions.assertNotNull(u, "Generated UUID must not be null");
	}


	@Test
	void testGenerateDifferentEachTime() {
		UUID u1 = UuidUtils.generate();
		UUID u2 = UuidUtils.generate();
		Assertions.assertNotEquals(u1, u2, "Two generated UUIDs should not be equal");
	}


	@Test
	void testGenerateValidFormat() {
		UUID u = UuidUtils.generate();
		// Parse its string form back into a UUID
		UUID parsed = UUID.fromString(u.toString());
		Assertions.assertEquals(u, parsed, "String form should parse back to same UUID");
	}
}