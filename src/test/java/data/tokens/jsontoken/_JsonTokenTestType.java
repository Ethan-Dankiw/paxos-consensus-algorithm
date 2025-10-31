package data.tokens.jsontoken;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("JsonToken Tests")
@SelectPackages("data.tokens.jsontoken")
@IncludeClassNamePatterns(".*Test")
public class _JsonTokenTestType {

}