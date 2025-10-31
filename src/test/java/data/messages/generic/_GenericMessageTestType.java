package data.messages.generic;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("GenericMessage Tests")
@SelectPackages("data.messages.generic")
@IncludeClassNamePatterns(".*Test")
public class _GenericMessageTestType {

}