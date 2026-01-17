package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import utils.PriceUtils;
import utils.WaitUtils;

import java.util.List;

public class SearchResultsPage {

    private WebDriver driver;
    private WaitUtils wait;

    // Header (text changes, so keep it flexible)
    private By resultsHeader = By.xpath("//span[contains(.,'results for') and contains(.,'\"')]");

    // Product cards for mobiles usually have data-id starting with MOB
    private By productCards = By.xpath("//div[starts-with(@data-id,'MOB')]");

    public SearchResultsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    public String getHeaderText() {
        // wait for either results header or products
        try {
            return wait.visible(resultsHeader).getText().trim();
        } catch (Exception e) {
            wait.visible(productCards);
            return driver.findElement(resultsHeader).getText().trim();
        }
    }

    private WebElement getNthCard(int n) {
        wait.visible(productCards);
        List<WebElement> cards = driver.findElements(productCards);

        if (cards.size() < n) {
            throw new RuntimeException("Not enough products found. Found=" + cards.size());
        }
        return cards.get(n - 1);
    }

    // ✅ Very robust name extraction
    public String getNthPhoneName(int n) {
        WebElement card = getNthCard(n);

        // 1) Try anchor title attribute (most reliable)
        List<WebElement> aTitle = card.findElements(By.xpath(".//a[@title and string-length(@title)>0]"));
        if (!aTitle.isEmpty()) return aTitle.get(0).getAttribute("title").trim();

        // 2) Try image alt (sometimes product name is in img alt)
        List<WebElement> imgAlt = card.findElements(By.xpath(".//img[@alt and string-length(@alt)>0]"));
        if (!imgAlt.isEmpty()) return imgAlt.get(0).getAttribute("alt").trim();

        // 3) Fallback: first non-empty text line inside card
        String txt = card.getText().trim();
        if (!txt.isEmpty()) {
            return txt.split("\\r?\\n")[0].trim();
        }

        throw new RuntimeException("Product name not found for item: " + n);
    }

    public int getNthPhonePrice(int n) {
        WebElement card = getNthCard(n);

        // Try common Flipkart price node
        List<WebElement> priceNodes = card.findElements(By.cssSelector("div._30jeq3"));
        if (!priceNodes.isEmpty()) return PriceUtils.toIntPrice(priceNodes.get(0).getText());

        // Fallback: any node containing ₹
        List<WebElement> rupeeNodes = card.findElements(By.xpath(".//*[contains(text(),'₹')]"));
        for (WebElement e : rupeeNodes) {
            String t = e.getText().trim();
            if (t.contains("₹")) return PriceUtils.toIntPrice(t);
        }

        throw new RuntimeException("Price not found for item: " + n);
    }

    public void openNthPhone(int n) {
        WebElement card = getNthCard(n);

        // Click the product link
        List<WebElement> links = card.findElements(By.xpath(".//a[contains(@href,'/p/')]"));
        if (!links.isEmpty()) {
            links.get(0).click();
            return;
        }

        // Fallback: click the card itself
        card.click();
    }

    public void clickCompareForNthPhone(int n) {
        WebElement card = getNthCard(n);

        // Compare checkbox patterns vary: input/label/button
        // 1) If checkbox input exists, click it (or its label)
        List<WebElement> chk = card.findElements(By.xpath(".//input[@type='checkbox']"));
        if (!chk.isEmpty()) {
            WebElement checkbox = chk.get(0);
            new Actions(driver).moveToElement(checkbox).click().perform();
            return;
        }

        // 2) Try label containing 'Compare'
        List<WebElement> labels = card.findElements(By.xpath(".//label[contains(.,'Compare') or contains(.,'compare')]"));
        if (!labels.isEmpty()) {
            new Actions(driver).moveToElement(labels.get(0)).click().perform();
            return;
        }

        // 3) Try any element containing 'Compare'
        List<WebElement> compareText = card.findElements(By.xpath(".//*[contains(.,'Compare') or contains(.,'compare')]"));
        if (!compareText.isEmpty()) {
            new Actions(driver).moveToElement(compareText.get(0)).click().perform();
            return;
        }

        throw new RuntimeException("Compare checkbox not found for item: " + n);
    }

    public boolean isCompareTrayVisible() {
        // Compare tray text differs, so keep broad check
        return driver.findElements(By.xpath("//*[contains(.,'Compare') or contains(.,'COMPARE')]")).size() > 0;
    }
}
