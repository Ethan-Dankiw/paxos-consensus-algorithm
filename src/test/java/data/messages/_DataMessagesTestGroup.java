package data.messages;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("Data Messages Tests")
@SelectPackages(
		{ "data.messages.generic", "data.messages.publickey" }
)
@IncludeClassNamePatterns(".*TestType")
public class _DataMessagesTestGroup {

}
