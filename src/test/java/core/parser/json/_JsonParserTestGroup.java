package core.parser.json;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("Json Parser")
@SelectPackages({ "core.parser.json" })
@IncludeClassNamePatterns(".*TestType")
public class _JsonParserTestGroup {

}
