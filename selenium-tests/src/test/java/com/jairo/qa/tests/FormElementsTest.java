package com.jairo.qa.tests;

import com.jairo.qa.pages.FormElementsPage;
import com.jairo.qa.support.BaseTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebElement;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Elementos de formulario")
class FormElementsTest extends BaseTest {

    @Test
    @DisplayName("TC-SEL-08 · Marcar y desmarcar checkboxes")
    void tc08_toggleCheckboxes() {
        FormElementsPage page = new FormElementsPage(driver).openCheckboxes();
        assertThat(page.checkboxes()).extracting(WebElement::isSelected).containsExactly(false, true);

        page.toggleCheckbox(0);
        page.toggleCheckbox(1);

        assertThat(page.checkboxes()).extracting(WebElement::isSelected).containsExactly(true, false);
    }

    @Test
    @DisplayName("TC-SEL-09 · Seleccionar una opción de la lista desplegable")
    void tc09_selectDropdownOption() {
        FormElementsPage page = new FormElementsPage(driver).openDropdown();
        assertThat(page.selectedOption()).isEqualTo("Please select an option");

        page.selectOption("Option 2");

        assertThat(page.selectedOption()).isEqualTo("Option 2");
    }
}
