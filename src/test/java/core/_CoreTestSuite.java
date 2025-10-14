package core;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("Core Unit Tests")
@SelectPackages(
		{ "core.crypto", "core.file", "core.message", "core.parser", "core.socket", "core.utils" }
)
@IncludeClassNamePatterns(".*TestGroup")
public class _CoreTestSuite {

}
