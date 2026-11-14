package tests;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.asserts.SoftAssert;

import java.lang.reflect.Method;

public class BaseTest {

    public WebDriver driver;
    public SoftAssert soft;

    public static ExtentReports extent;
    public ExtentTest test;

    @BeforeSuite
    public void setupReport(){
        // Start Report HTML
        ExtentSparkReporter spark = new ExtentSparkReporter("reports/myReport.html");
        spark.config().setDocumentTitle("DEPI Automation Testers");

        extent = new ExtentReports();
        extent.attachReporter(spark);

        extent.setSystemInfo("Tester Name","Omar");
        extent.setSystemInfo("Browser","Chrome");
        extent.setSystemInfo("OS",System.getProperty("os.name"));

    }

    @BeforeMethod
    public void start(Method method){
        test = extent.createTest(method.getName());

        driver = new ChromeDriver();
        driver.manage().window().maximize();
        soft = new SoftAssert();
//        driver.get("https://www.automationexercise.com/");
//        driver.get("https://demowebshop.tricentis.com/");
//        driver.get("https://the-internet.herokuapp.com/drag_and_drop");
        driver.get("https://the-internet.herokuapp.com/context_menu");

        test.info("Browser opened and navigated to website");
    }

    // Test

    @AfterMethod
    public void finish(ITestResult result){

        if (result.getStatus() == ITestResult.FAILURE){
            test.fail(result.getThrowable());
        } else if (result.getStatus() == ITestResult.SUCCESS){
            test.pass("Test Passssssssssssed!");
        }else {
            test.skip("test Skipped");
        }

        driver.quit();
    }

    @AfterSuite
    public void finishReport(){
        extent.flush();
    }

}
