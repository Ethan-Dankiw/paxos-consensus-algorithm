package data.tokens;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("Data Tokens Tests")
@SelectPackages(
		{ "data.tokens.jsontoken" }
)
@IncludeClassNamePatterns(".*TestType")
public class _DataTokensTestGroup {

}
