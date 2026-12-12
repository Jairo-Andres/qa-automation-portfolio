package com.jairo.qa.tests;

import com.jairo.qa.pages.DynamicLoadingPage;
import com.jairo.qa.support.BaseTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Carga dinámica")
class DynamicContentTest extends BaseTest {

    @ParameterizedTest(name = "ejemplo {0}")
    @DisplayName("TC-SEL-04 · El contenido cargado de forma asíncrona aparece con espera explícita")
    @ValueSource(ints = {1, 2})
    void tc04_dynamicContentAppears(int example) {
        String result = new DynamicLoadingPage(driver).open(example).startAndGetResult();

        assertThat(result).isEqualTo("Hello World!");
    }
}
