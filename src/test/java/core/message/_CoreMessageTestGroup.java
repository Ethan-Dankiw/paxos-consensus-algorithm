package core.message;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("Messaging Unit Tests")
@SelectPackages(
		{ "core.message.factory", "core.message.serializer", "core.message.signer", "core.message.verifier" }
)
@IncludeClassNamePatterns(".*TestType")
public class _CoreMessageTestGroup {

}
