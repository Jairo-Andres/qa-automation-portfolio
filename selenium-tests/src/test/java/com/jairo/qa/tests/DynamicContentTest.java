package com.jairo.qa.tests;

import com.jairo.qa.pages.DynamicLoadingPage;
import com.jairo.qa.support.BaseTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("UI · Selenium")
@Owner("Jairo Sierra")
@Feature("Carga dinámica")
@DisplayName("Carga dinámica")
class DynamicContentTest extends BaseTest {

    @ParameterizedTest(name = "ejemplo {0}")
    @DisplayName("TC-SEL-04 · El contenido cargado de forma asíncrona aparece con espera explícita")
    @ValueSource(ints = {1, 2})
    @TmsLink("QA-7")
    @Severity(SeverityLevel.NORMAL)
    void tc04_dynamicContentAppears(int example) {
        String result = new DynamicLoadingPage(driver).open(example).startAndGetResult();

        assertThat(result).isEqualTo("Hello World!");
    }
}
