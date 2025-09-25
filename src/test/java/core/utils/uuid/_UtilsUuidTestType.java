package core.utils.uuid;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("UUID Utils")
@SelectPackages("core.utils.uuid")
@IncludeClassNamePatterns(".*Test")
public class _UtilsUuidTestType {

}
