package core.file;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("File Unit Tests")
@SelectPackages({ "core.file.reader" })
@IncludeClassNamePatterns(".*TestType")
public class _CoreFileTestGroup {

}
