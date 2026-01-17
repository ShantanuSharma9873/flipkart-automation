package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.WaitUtils;

public class ProductPage {

    private WebDriver driver;
    private WaitUtils wait;

    // Locators (Flipkart changes often, so keep them flexible)

    // Add to cart button
    private By addToCartBtn = By.xpath(
            "//button[contains(.,'Add to cart') or contains(.,'ADD TO CART') or contains(.,'Add to Cart')]"
    );

    // Go to cart button (sometimes shown after add)
    private By goToCartBtn = By.xpath(
            "//button[contains(.,'GO TO CART') or contains(.,'Go to cart') or contains(.,'Go To Cart')]" +
            " | //a[contains(.,'GO TO CART') or contains(.,'Go to cart')]"
    );

    // Cart icon (fallback)
    private By cartIcon = By.xpath(
            "//a[contains(@href,'viewcart') or contains(@href,'cart')]" +
            " | //span[contains(text(),'Cart')]/ancestor::a[1]"
    );

    // Cart page indicator (used to confirm we actually reached cart)
    private By placeOrderBtn = By.xpath(
            "//span[contains(text(),'Place Order') or contains(text(),'PLACE ORDER')]"
    );

    public ProductPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    // Click only Add to cart
    public void clickAddToCart() {
        wait.clickable(addToCartBtn).click();
    }

    // Click Add to cart + try to reach cart page (recommended)
    public void addToCartAndGoToCart() {

        // Click Add to cart
        wait.clickable(addToCartBtn).click();

        // If it already navigated to cart, stop
        if (isCartUrl()) return;

        // Try "Go to cart" if it appears
        try {
            wait.clickable(goToCartBtn).click();
            return;
        } catch (Exception ignored) {}

        // If still not in cart URL, try clicking Cart icon
        if (!isCartUrl()) {
            try {
                wait.clickable(cartIcon).click();
            } catch (Exception ignored) {}
        }
    }

    // Verification method used in your Assert
    public boolean isItemAddedToCart() {

        // PASS if url indicates cart
        if (isCartUrl()) return true;

        // PASS if "Go to cart" became visible
        try {
            wait.visible(goToCartBtn);
            return true;
        } catch (Exception ignored) {}

        // PASS if Place Order visible (Cart page loaded)
        try {
            wait.visible(placeOrderBtn);
            return true;
        } catch (Exception ignored) {}

        return false;
    }

    private boolean isCartUrl() {
        try {
            String url = driver.getCurrentUrl().toLowerCase();
            return url.contains("viewcart") || url.contains("cart");
        } catch (Exception e) {
            return false;
        }
    }
}
