package nodes.server;

import nodes.server.nameserver._NameServerTestType;
import nodes.server.serverconfigmanager._ServerConfigManagerTestType;
import nodes.server.serverinitialiser._ServerInitialiserTestType;
import nodes.server.serversocketmanager._ServerSocketManagerTestType;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("Server Tests")
@SelectClasses({
		_NameServerTestType.class,
		_ServerConfigManagerTestType.class,
		_ServerInitialiserTestType.class,
		_ServerSocketManagerTestType.class
})
public class _ServerTestGroup {
}