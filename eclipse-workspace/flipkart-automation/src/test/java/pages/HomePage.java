package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import utils.WaitUtils;

public class HomePage {

    private WebDriver driver;
    private WaitUtils wait;

    private By closeLoginPopup = By.cssSelector("button._2KpZ6l._2doB4z");
    private By searchBox = By.name("q");

    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    public void closeLoginPopupIfPresent() {
        try {
            // Do NOT wait 15 seconds if popup isn't there
            if (driver.findElements(closeLoginPopup).size() > 0) {
                driver.findElement(closeLoginPopup).click();
            }
        } catch (Exception ignored) {
        }

    }

    public void search(String keyword) {
        wait.visible(searchBox).clear();
        wait.visible(searchBox).sendKeys(keyword, Keys.ENTER);
    }

}
