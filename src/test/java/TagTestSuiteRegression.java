import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.IncludeTags;

@Suite
@SelectClasses({
        ProductStockTest.class
})
@IncludeTags({"regression"})
public class TagTestSuiteRegression {
}
