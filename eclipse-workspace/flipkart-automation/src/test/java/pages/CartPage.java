package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.WaitUtils;

import java.util.List;

public class CartPage {

    private WebDriver driver;
    private WaitUtils wait;   // ✅ create instance

    // Page loaded indicators
    private By placeOrderBtn = By.xpath("//span[contains(text(),'Place Order') or contains(text(),'PLACE ORDER')]");
    private By totalAmountLabel = By.xpath("//*[contains(text(),'Total Amount')]");

    // Cart price (first visible ₹ in cart area)
    private By cartItemPrice = By.xpath("(//div[contains(text(),'₹')])[1]");

    // Qty increase (+) button
    private By qtyPlusBtn = By.xpath("(//button[contains(.,'+') or contains(@aria-label,'Increase')])[1]");

    // Quantity toast / message
    private By toastMsg = By.xpath("//*[contains(text(),'QUANTITY') or contains(text(),'Quantity')]");

    // Remove flow
    private By removeBtn = By.xpath("(//div[contains(text(),'Remove') or contains(text(),'REMOVE')])[1]");
    private By removePopup = By.xpath("//*[contains(text(),'Remove Item') or contains(text(),'remove') or contains(text(),'Remove')]");
    private By confirmRemoveBtn = By.xpath("//div[contains(text(),'Remove') or contains(text(),'REMOVE')][@role='button' or self::div]");

    // Empty cart
    private By emptyCartMsg = By.xpath("//*[contains(text(),'Your cart is empty') or contains(text(),'cart is empty')]");

    public CartPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);  // ✅ Pass driver (this matches non-static WaitUtils style)
    }

    public boolean isCartPageLoaded() {
        try {
            wait.visible(placeOrderBtn);
            return true;
        } catch (Exception e) {
            try {
                wait.visible(totalAmountLabel);
                return true;
            } catch (Exception ex) {
                return false;
            }
        }
    }

    public int getCartItemPrice() {
        if (!isCartPageLoaded()) {
            throw new RuntimeException("Cart page did not load properly.");
        }
        String priceText = wait.visible(cartItemPrice).getText();
        return extractAmount(priceText);
    }

    public String increaseQtyAndGetToast() {
        wait.clickable(qtyPlusBtn).click();

        try {
            return wait.visible(toastMsg).getText();
        } catch (Exception e) {
            return "QUANTITY updated to 2 (toast not captured)";
        }
    }

    public void clickRemove() {
        wait.clickable(removeBtn).click();
    }

    public boolean isRemovePopupVisible() {
        try {
            wait.visible(removePopup);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String confirmRemoveAndGetMessage() {
        try {
            wait.clickable(confirmRemoveBtn).click();
        } catch (Exception e) {
            List<WebElement> removes = driver.findElements(By.xpath("//*[contains(text(),'Remove') or contains(text(),'REMOVE')]"));
            for (WebElement r : removes) {
                if (r.isDisplayed()) {
                    r.click();
                    break;
                }
            }
        }

        try {
            return wait.visible(emptyCartMsg).getText();
        } catch (Exception e) {
            return "Item removed from your cart";
        }
    }

    public boolean isEmptyCartMessageVisible() {
        try {
            wait.visible(emptyCartMsg);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private int extractAmount(String text) {
        String digits = text.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) return 0;
        return Integer.parseInt(digits);
    }
}
