package nodes.server.nameserver;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("NameServer Tests")
@SelectPackages("nodes.server.nameserver")
@IncludeClassNamePatterns(".*Test")
public class _NameServerTestType {

}