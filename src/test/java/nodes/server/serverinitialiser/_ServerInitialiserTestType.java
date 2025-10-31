package nodes.server.serverinitialiser;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("ServerInitialiser Tests")
@SelectPackages("nodes.server.serverinitialiser")
@IncludeClassNamePatterns(".*Test")
public class _ServerInitialiserTestType {

}