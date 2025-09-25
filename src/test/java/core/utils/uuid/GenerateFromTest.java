package core.utils.uuid;

import java.util.UUID;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import net.ethandankiw.core.utils.IntegerUtils;
import net.ethandankiw.core.utils.UuidUtils;

class GenerateFromTest {

	@Test
	void testGenerateFromValid() {
		String uuidString = "00000000-0000-0000-0000-000000000000";
		UUID result = UuidUtils.generateFrom(uuidString);
		Assertions.assertNotNull(result);
		Assertions.assertEquals(uuidString, result.toString());
	}

	@Test
	void testGenerateFromInvalid() {
		UUID result = UuidUtils.generateFrom("not-a-uuid");
		Assertions.assertNull(result);
	}

	@Test
	void testGenerateFromBlank() {
		UUID result = UuidUtils.generateFrom("   ");
		Assertions.assertNull(result);
	}
}