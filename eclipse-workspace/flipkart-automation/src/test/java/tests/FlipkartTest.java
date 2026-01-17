package tests;

import base.BaseTest;
import base.DriverFactory;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.HomePage;
import pages.ProductPage;
import pages.SearchResultsPage;
import utils.ScreenshotUtils;
import utils.SlowMo;

public class FlipkartTest extends BaseTest {

    @Test
    public void flipkartAssessment() {

        WebDriver driver = DriverFactory.getDriver();
        System.out.println("Screenshots will be saved under: target/screenshots/");

        HomePage home = new HomePage(driver);
        SearchResultsPage results = new SearchResultsPage(driver);

        // 1) Close popup (if any)
        home.closeLoginPopupIfPresent();
        SlowMo.pause();
        ScreenshotUtils.capture(driver, "01_Home_After_Closing_Popup");

        // 2) Search "mobile"
        home.search("mobile");
        SlowMo.pause();
        ScreenshotUtils.capture(driver, "02_After_Search_Mobile");

        // 3) Verify header contains results for mobile
        String header = results.getHeaderText();
        Assert.assertTrue(
                header.toLowerCase().contains("results for") && header.toLowerCase().contains("mobile"),
                "Header mismatch: " + header
        );
        ScreenshotUtils.capture(driver, "03_SearchResults_Header_Verified");

        // 4) Compare 10th phone
        results.clickCompareForNthPhone(10);
        SlowMo.pause();
        Assert.assertTrue(results.isCompareTrayVisible(), "Compare tray not visible after 10th selection");
        ScreenshotUtils.capture(driver, "04_Compare_10_Selected");

        // 5) Compare 11th phone
        results.clickCompareForNthPhone(11);
        SlowMo.pause();
        Assert.assertTrue(results.isCompareTrayVisible(), "Compare tray not visible after 11th selection");
        ScreenshotUtils.capture(driver, "05_Compare_11_Selected");

        // 6) Store 10th phone name + price (for verification)
        String productName = results.getNthPhoneName(10);
        int listPrice = results.getNthPhonePrice(10);
        System.out.println("Selected product: " + productName);
        System.out.println("List price: " + listPrice);

        // 7) Open 10th product (usually opens new tab)
        String parentWindow = driver.getWindowHandle();
        results.openNthPhone(10);
        SlowMo.pause();
        ScreenshotUtils.capture(driver, "06_Product_Clicked_NewTab");

        // Switch to newly opened tab
        for (String w : driver.getWindowHandles()) {
            if (!w.equals(parentWindow)) {
                driver.switchTo().window(w);
                break;
            }
        }
        SlowMo.pause();
        ScreenshotUtils.capture(driver, "07_Switched_To_Product_Tab");

        // 8) Add to cart and go to cart (robust method)
        ProductPage product = new ProductPage(driver);
        product.addToCartAndGoToCart();
        SlowMo.pause();
        ScreenshotUtils.capture(driver, "08_After_AddToCart_And_GoToCart");

        // 9) Verify item was added to cart successfully
        Assert.assertTrue(product.isItemAddedToCart(), "Item was not added to cart successfully");
        ScreenshotUtils.capture(driver, "09_ItemAddedToCart_Verified");

        // 10) Cart validations
        CartPage cart = new CartPage(driver);

        // Cart page loaded
        Assert.assertTrue(cart.isCartPageLoaded(), "Cart page did not load properly");
        ScreenshotUtils.capture(driver, "10_CartPage_Loaded");

        // Compare item price in cart with listing price
        int cartItemPrice = cart.getCartItemPrice();
        System.out.println("Cart item price: " + cartItemPrice);

        Assert.assertEquals(
                cartItemPrice,
                listPrice,
                "Price mismatch. List=" + listPrice + ", Cart=" + cartItemPrice
        );
        ScreenshotUtils.capture(driver, "11_Cart_Price_Verified");

        // 11) Increase qty and verify toast/message
        String toast = cart.increaseQtyAndGetToast();
        System.out.println("Toast after qty increase: " + toast);

        Assert.assertTrue(
                toast.toLowerCase().contains("quantity") && toast.contains("2"),
                "Toast mismatch: " + toast
        );
        ScreenshotUtils.capture(driver, "12_Qty_Increased_Toast_Verified");

        // 12) Remove item validations
        cart.clickRemove();
        SlowMo.pause();
        Assert.assertTrue(cart.isRemovePopupVisible(), "Remove popup not visible");
        ScreenshotUtils.capture(driver, "13_Remove_Popup_Visible");

        String removedMsg = cart.confirmRemoveAndGetMessage();
        System.out.println("Remove message: " + removedMsg);

        Assert.assertTrue(
                removedMsg.toLowerCase().contains("cart") || removedMsg.toLowerCase().contains("empty"),
                "Remove message mismatch: " + removedMsg
        );
        ScreenshotUtils.capture(driver, "14_Item_Removed_Message_Verified");

        // 13) Empty cart verification
        Assert.assertTrue(cart.isEmptyCartMessageVisible(), "Empty cart message not visible");
        ScreenshotUtils.capture(driver, "15_Empty_Cart_Message_Verified");
    }
}
