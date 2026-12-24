package com.jairo.qa.bdd.steps;

import com.jairo.qa.bdd.pages.CatalogPage;
import com.jairo.qa.bdd.pages.LoginPage;
import com.jairo.qa.bdd.support.Browser;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;

import static org.assertj.core.api.Assertions.assertThat;

public class SessionSteps {

    private static final String CUSTOMER = "standard_user";

    private final Browser browser;

    public SessionSteps(Browser browser) {
        this.browser = browser;
    }

    @Dado("que inicié sesión como cliente")
    public void loginAsCustomer() {
        loginWithProfile(CUSTOMER);
    }

    /** Perfiles públicos de saucedemo: problem_user, error_user, visual_user… */
    @Dado("que inicié sesión con el perfil {string}")
    public void loginWithProfile(String user) {
        new LoginPage(browser.driver()).open().loginAs(user);
    }

    @Dado("que no he iniciado sesión")
    public void noSession() {
        new LoginPage(browser.driver()).open();
    }

    @Cuando("cierro sesión")
    public void logout() {
        new CatalogPage(browser.driver()).logout();
        assertThat(new LoginPage(browser.driver()).isDisplayed()).as("formulario de login visible").isTrue();
    }

    @Cuando("vuelvo a iniciar sesión como cliente")
    public void loginAgain() {
        loginAsCustomer();
    }

    @Cuando("otra persona inicia sesión con el perfil {string} en el mismo navegador")
    public void someoneElseLogsIn(String user) {
        loginWithProfile(user);
    }

    @Cuando("abro directamente la dirección {string}")
    public void openPath(String path) {
        browser.driver().get(Browser.BASE_URL + path);
    }

    @Entonces("la tienda me pide iniciar sesión para ver {string}")
    public void loginRequired(String path) {
        LoginPage page = new LoginPage(browser.driver());
        assertThat(page.errorMessage()).contains("You can only access '" + path + "' when you are logged in.");
        assertThat(page.isDisplayed()).as("formulario de login visible").isTrue();
    }
}
