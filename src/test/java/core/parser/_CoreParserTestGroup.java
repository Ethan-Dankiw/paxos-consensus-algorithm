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
		"core.parser.json.parser",
		"core.parser.json.tokenizer",
})
@IncludeClassNamePatterns(".*TestType")
public class _CoreParserTestGroup {

}
