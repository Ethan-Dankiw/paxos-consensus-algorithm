package core.utils;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("Utility Unit Tests")
@SelectPackages(
		{ "core.utils.base64", "core.utils.integer", "core.utils.json", "core.utils.map", "core.utils.time",
				"core.utils.uuid" }
)
@IncludeClassNamePatterns(".*TestType")
public class _CoreUtilsTestGroup {

}
