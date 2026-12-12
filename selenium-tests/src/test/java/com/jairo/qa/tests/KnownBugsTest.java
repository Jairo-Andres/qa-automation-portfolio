package com.jairo.qa.tests;

import com.jairo.qa.pages.ImagesPage;
import com.jairo.qa.pages.TyposPage;
import com.jairo.qa.support.BaseTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests que describen el comportamiento ESPERADO y hoy fallan por defectos reales de la app.
 * Están excluidos de la ejecución normal (grupo "known-bug") para no bloquear el pipeline;
 * se ejecutan con:  mvn test -Pknown-bugs
 * Cada defecto está registrado en docs/BUGS.md y en Jira.
 */
@Tag("known-bug")
@DisplayName("Bugs conocidos")
class KnownBugsTest extends BaseTest {

    @Test
    @DisplayName("TC-SEL-11 · Todas las imágenes de la página cargan (BUG-04)")
    void tc11_allImagesLoad() {
        assertThat(new ImagesPage(driver).open().brokenImages())
                .as("imágenes rotas")
                .isEmpty();
    }

    @Test
    @DisplayName("TC-SEL-12 · El texto de la página no contiene erratas en 20 cargas (BUG-05)")
    void tc12_noTypos() {
        // La errata aparece de forma aleatoria, así que se recarga varias veces la página
        TyposPage page = new TyposPage(driver);
        for (int i = 1; i <= 20; i++) {
            assertThat(page.open().text())
                    .as("carga %d", i)
                    .contains("Sometimes you'll see a typo, other times you won't.");
        }
    }
}
