package iscteiul.ista.blackbattleship.selenide87711;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.chrome.ChromeOptions;
import iscteiul.ista.blackbattleship.selenide87711.pages.UserStory12Page;

import static com.codeborne.selenide.Selenide.closeWebDriver;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes JUnit da User Story 12 (Selenide).
 * Verifica a navegação para o histórico de jogos ("History").
 * Inclui a recusa das cookies e o login antes da ação principal.
 */
public class UserStory12SelenideTest {
    private UserStory12Page page;

    /** Configura o Chrome, o tempo de espera e o Allure e cria o Page Object (Page Factory). */
    @BeforeEach
    void setUp() {
        Configuration.browser = "chrome";
        Configuration.browserCapabilities = new ChromeOptions().addArguments("--start-maximized");
        Configuration.timeout = 20_000; // equivalente ao WebDriverWait de 20 s
        SelenideLogger.addListener("AllureSelenide",
                new AllureSelenide().screenshots(true).savePageSource(false));
        page = Selenide.page(UserStory12Page.class);
    }

    /** Abre o jogo, recusa cookies, faz login, seleciona History e verifica o destino. */
    @Test
    void testUserStory12() {
        page.openGame();
        page.rejectCookies();
        page.login();
        page.openHistory();
        assertTrue(page.isHistoryPageOpen(),
                "Não foi aberta a página History.");
    }

    /** Fecha o navegador depois de cada teste. */
    @AfterEach
    void tearDown() {
        SelenideLogger.removeListener("AllureSelenide");
        closeWebDriver();
    }
}
