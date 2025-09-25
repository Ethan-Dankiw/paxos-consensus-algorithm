package core.utils.uuid;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import net.ethandankiw.core.utils.UuidUtils;

class VerifyTest {

	@Test
	void testVerifyValid() {
		boolean result = UuidUtils.verify("00000000-0000-0000-0000-000000000000");
		Assertions.assertTrue(result);
	}


	@Test
	void testVerifyInvalid() {
		boolean result = UuidUtils.verify("not-a-uuid");
		Assertions.assertFalse(result);
	}


	@Test
	void testVerifyBlank() {
		boolean result = UuidUtils.verify("   ");
		Assertions.assertFalse(result);
	}
}