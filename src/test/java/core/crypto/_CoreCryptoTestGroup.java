package core.crypto;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("Crypto Unit Tests")
@SelectPackages(
		{ "core.crypto.keymanager" }
)
@IncludeClassNamePatterns(".*TestType")
public class _CoreCryptoTestGroup {

}
