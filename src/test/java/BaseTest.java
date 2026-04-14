import io.restassured.response.Response;
import org.apache.commons.io.FileUtils;
import org.example.User;
import org.example.UserApiClient;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.io.IOException;
import java.time.Duration;


public class BaseTest {

    protected WebDriver driver;
    protected UserApiClient apiClient;
    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

    @BeforeEach
    void setUp() {
        apiClient = new UserApiClient("http://localhost:8080");
        ChromeOptions options = new ChromeOptions();
        options.setBrowserVersion("147");
        options.addArguments("--headless=new");
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
    }

    @Test
    public void someTest() {
        User user = new User("Mike","mike_mail@gmail.com",28);
        Response createResp = apiClient.createUser(user);

        Assertions.assertEquals(200,createResp.statusCode());

        String userID = createResp.getHeader("id");

        driver.get("https://www.userbase.com");

        wait.until(ExpectedConditions.elementToBeClickable(By.id("searchUser"))).click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("name"))).sendKeys("Mike");
        driver.findElement(By.id("make_search")).click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[text()='Mike']")));

        Assertions.assertEquals(200,apiClient.deleteUser(userID));

        driver.get("https://www.userbase.com");

        wait.until(ExpectedConditions.elementToBeClickable(By.id("searchUser"))).click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("name"))).sendKeys("Mike");
        driver.findElement(By.id("make_search")).click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[text()='User not found']")));
    }

    @AfterEach
    void tearDown() {
        File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        try {
            FileUtils.copyFile(src, new File("resources/screen.png"));
        } catch (IOException e) {
            Assertions.fail(e);
        }
        driver.quit();
    }
}