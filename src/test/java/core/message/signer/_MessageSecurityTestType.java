package core.message.signer;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("Message Signer")
@SelectPackages("core.message.signer")
@IncludeClassNamePatterns(".*Test")
public class _MessageSecurityTestType {

}
