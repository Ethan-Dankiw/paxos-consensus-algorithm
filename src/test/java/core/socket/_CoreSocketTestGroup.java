package core.socket;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("Socket Unit Tests")
@SelectPackages(
		{ "core.socket.client", "core.socket.server", "core.socket.stream.input", "core.socket.stream.integration",
				"core.socket.stream.output" }
)
@IncludeClassNamePatterns(".*TestType")
public class _CoreSocketTestGroup {

}
