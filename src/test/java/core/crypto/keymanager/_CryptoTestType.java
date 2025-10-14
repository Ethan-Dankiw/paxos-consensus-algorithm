package core.crypto.keymanager;

import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("Key Manager")
@SelectPackages({ "core.crypto.keymanager" })
@IncludeClassNamePatterns(".*Test")
class _CryptoTestType {

}
