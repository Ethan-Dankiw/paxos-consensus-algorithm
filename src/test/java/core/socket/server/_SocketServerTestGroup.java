package core.socket.server;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("Server Socket")
@SelectPackages("core.socket.server")
@IncludeClassNamePatterns(".*Test")
public class _SocketServerTestGroup {

}
