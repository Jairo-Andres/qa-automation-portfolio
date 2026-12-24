package com.jairo.qa.bdd.pages;

import org.openqa.selenium.WebDriver;

public class CatalogPage extends BasePage {

    public CatalogPage(WebDriver driver) {
        super(driver);
    }

    public void addToCart(String product) {
        click(dataTest("add-to-cart-" + slug(product)));
    }

    /** "Sauce Labs Bike Light" → "sauce-labs-bike-light", como en los data-test de la tienda. */
    static String slug(String product) {
        return product.toLowerCase().replace(' ', '-');
    }
}
