package nodes.client;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

import nodes.client.councilmember._CouncilMemberTestType;

@Suite
@SuiteDisplayName("Client Tests")
@SelectClasses(
		{ _CouncilMemberTestType.class }
)
public class _ClientTestGroup {

}