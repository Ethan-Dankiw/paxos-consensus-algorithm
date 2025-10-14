package data;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("Data Unit Tests")
@SelectPackages(
		{ "data.tokens", "data.messages" }
)
@IncludeClassNamePatterns(".*TestGroup")
public class _DataTestSuite {

}
