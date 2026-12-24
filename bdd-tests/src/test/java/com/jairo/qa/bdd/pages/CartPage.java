package com.jairo.qa.bdd.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CartPage extends BasePage {

    private static final By CHECKOUT = dataTest("checkout");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public void remove(String product) {
        click(dataTest("remove-" + CatalogPage.slug(product)));
    }

    public void checkout() {
        click(CHECKOUT);
        waitForTitle("Checkout: Your Information");
    }

    public boolean canCheckout() {
        return visible(CHECKOUT).isEnabled();
    }
}
