package core.parser;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("Parser Unit Tests")
@SelectPackages({
		"core.parser.file",
		"core.parser.config",
		"core.parser.json"
})
@IncludeClassNamePatterns(".*TestGroup")
public class _JavaParserTestSuite {

}
