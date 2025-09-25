package core.parser.file;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("File Parser")
@SelectPackages({ "core.parser.file" })
@IncludeClassNamePatterns(".*Test")
public class _FileParserTestGroup {

}
