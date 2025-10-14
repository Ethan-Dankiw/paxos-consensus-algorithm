package nodes.client;

import nodes.client.councilmember._CouncilMemberTestType;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("Client Tests")
@SelectClasses({
		_CouncilMemberTestType.class
})
public class _ClientTestGroup {
}