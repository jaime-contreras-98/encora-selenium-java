package org.encora;

import org.encora.fixtures.FlightData;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import java.time.Duration;
import java.time.LocalDateTime;

public class NearpediaTest {

    protected WebDriver driver;
    protected WebDriverWait wait;

    @BeforeTest
    public void beforeTests() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        //        driver.get("file:///" + System.getProperty("user.dir") + "/encora-selenium-java/src/main/resources/site/index.html");
        driver.get("file:///Users/jaime.contreras/Downloads/encora-selenium-java/src/main/resources/site/index.html");
        wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    @Test
    public void createReservationTest() {
        String departingDate = LocalDateTime.now().getDayOfMonth() + "/" + LocalDateTime.now().getMonthValue() + "/" + LocalDateTime.now().getYear();
        String returningDate = (LocalDateTime.now().getDayOfMonth() + 5) + "/" + LocalDateTime.now().getMonthValue() + "/" + LocalDateTime.now().getYear();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div > h1")));
        Assert.assertEquals(driver.findElement(By.cssSelector("div > h1")).getText(), FlightData.STAYS_LBL_TXT);

        driver.findElement(By.cssSelector("#navbarSupportedContent > ul > li:nth-child(2)")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div > h1")));
        Assert.assertEquals(driver.findElement(By.cssSelector("div > h1")).getText(), FlightData.FLIGHTS_LBL_TXT);

        driver.findElements(By.cssSelector("#flight-from > option")).stream().filter(ele -> ele.getText().contains("CDMX")).findFirst().get().click();
        driver.findElements(By.cssSelector("#flight-to > option")).stream().filter(ele -> ele.getText().contains("La Habana")).findFirst().get().click();
        driver.findElement(By.id("departing")).sendKeys(departingDate);
        driver.findElement(By.id("returning")).sendKeys(returningDate);
        driver.findElement(By.cssSelector(".btn.btn-primary")).click();

        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".preloader-animation")));
        Assert.assertEquals(driver.findElement(By.cssSelector("div > h1")).getText(), FlightData.RESULTS_LBL_TXT);
        driver.findElements(By.cssSelector("#sort > option")).stream().filter(ele -> ele.getText().contains("ascending")).findFirst().get().click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".preloader-animation")));

        for(int i=0; i<driver.findElements(By.xpath("//span[@class='price']")).size() - 1; i++) {
            boolean isNumberAscendant = false;
            int currentPriceTxt = Integer.parseInt(driver.findElements(By.xpath("//span[@class='price']")).get(i).getText().split("\\$")[1]);
            int majorPriceTxt = Integer.parseInt(driver.findElements(By.xpath("//span[@class='price']")).get(i + 1).getText().split("\\$")[1]);

            if (currentPriceTxt >= majorPriceTxt) {
                isNumberAscendant = true;
                Assert.assertTrue(isNumberAscendant);
                System.out.printf("Compared %d with %d, %d is ascendant. \n", currentPriceTxt, majorPriceTxt, currentPriceTxt);
            }
        }
    }

    @AfterTest
    public void afterTests() {
        driver.quit();
    }
}
