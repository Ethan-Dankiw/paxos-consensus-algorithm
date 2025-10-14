package nodes;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("Node Unit Tests")
@SelectPackages(
		{ "nodes.client", "nodes.server" }
)
@IncludeClassNamePatterns(".*TestGroup")
public class _NodesTestSuite {

}