package core.parser.config;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("Config Parser")
@SelectPackages({ "core.parser.config" })
@IncludeClassNamePatterns(".*Test")
public class _ConfigParserTestGroup {

}
