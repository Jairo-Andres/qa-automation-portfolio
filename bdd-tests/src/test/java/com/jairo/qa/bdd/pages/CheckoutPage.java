package com.jairo.qa.bdd.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;

import java.math.BigDecimal;

/** Los tres pasos de la compra: datos de envío, resumen y confirmación. */
public class CheckoutPage extends BasePage {

    private static final By FIRST_NAME = dataTest("firstName");
    private static final By LAST_NAME = dataTest("lastName");
    private static final By POSTAL_CODE = dataTest("postalCode");
    private static final By CONTINUE = dataTest("continue");
    private static final By CANCEL = dataTest("cancel");
    private static final By FINISH = dataTest("finish");
    private static final By SUBTOTAL = dataTest("subtotal-label");
    private static final By TAX = dataTest("tax-label");
    private static final By TOTAL = dataTest("total-label");
    private static final By CONFIRMATION = dataTest("complete-header");

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    public void fillShipping(String firstName, String lastName, String postalCode) {
        type(FIRST_NAME, firstName);
        type(LAST_NAME, lastName);
        type(POSTAL_CODE, postalCode);
        click(CONTINUE);
    }

    public void waitForSummary() {
        waitForTitle("Checkout: Overview");
    }

    public void cancel() {
        click(CANCEL);
    }

    public void finish() {
        click(FINISH);
    }

    public BigDecimal subtotal() {
        return amount(SUBTOTAL);
    }

    public BigDecimal tax() {
        return amount(TAX);
    }

    public BigDecimal total() {
        return amount(TOTAL);
    }

    /** Mensaje final, o texto vacío si la página no llega a confirmar el pedido. */
    public String confirmation() {
        try {
            return visible(CONFIRMATION).getText();
        } catch (TimeoutException e) {
            return "";
        }
    }

    /** "Item total: $29.99" → 29.99 */
    private BigDecimal amount(By label) {
        String text = visible(label).getText();
        return new BigDecimal(text.substring(text.indexOf('$') + 1));
    }
}
