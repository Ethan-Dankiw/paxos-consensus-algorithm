package core.message.verifier;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("Message Verifier")
@SelectPackages("core.message.verifier")
@IncludeClassNamePatterns(".*Test")
public class _MessageVerifierTestType {

}
