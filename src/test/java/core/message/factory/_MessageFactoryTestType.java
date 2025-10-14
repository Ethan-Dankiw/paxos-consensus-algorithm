package core.message.factory;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("Message Factory")
@SelectPackages("core.message.factory")
@IncludeClassNamePatterns(".*Test")
public class _MessageFactoryTestType {

}
