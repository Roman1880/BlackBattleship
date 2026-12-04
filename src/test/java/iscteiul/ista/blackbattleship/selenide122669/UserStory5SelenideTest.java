package iscteiul.ista.blackbattleship.selenide122669;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.selenide.AllureSelenide;
import iscteiul.ista.blackbattleship.selenide122669.pages.UserStory5Page;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.closeWebDriver;
import static com.codeborne.selenide.Selenide.page;
import static com.codeborne.selenide.Selenide.title;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes de aceitação com Selenide para a User Story 5: guias do jogo.
 */
@Epic("Parte 1-B - Testes de aceitação")
@Feature("US5 - Guias e instruções")
public class UserStory5SelenideTest {

    private UserStory5Page userStory5Page;

    /** Configura o Selenide e liga-o ao relatório Allure. */
    @BeforeAll
    public static void setUpAll() {
        Configuration.browser = "chrome";
        Configuration.browserSize = "1280x800";
        Configuration.timeout = 15000;
        Configuration.pageLoadStrategy = "eager";
        SelenideLogger.addListener("AllureSelenide", new AllureSelenide());
    }

    /** Abre a página de guias antes de cada teste. */
    @BeforeEach
    public void setUp() {
        userStory5Page = page(UserStory5Page.class);
        userStory5Page.openGuides();
    }

    /** Fecha o navegador no fim de cada teste. */
    @AfterEach
    public void tearDown() {
        closeWebDriver();
    }

    /** Valida o título e o cabeçalho da página de guias. */
    @Test
    @Story("Abrir a página de guias")
    @Severity(SeverityLevel.CRITICAL)
    @Description("A página de documentação abre e apresenta o cabeçalho 'Game Guides'.")
    @DisplayName("US5 - a página de guias abre corretamente")
    public void testGuidesPageOpens() {
        assertTrue(title().contains("Game Guides"), "Título inesperado: " + title());
        userStory5Page.heading.shouldBe(visible).shouldHave(text("Game Guides"));
    }

    /** Valida que os guias publicados estão acessíveis. */
    @Test
    @Story("Consultar os guias publicados")
    @Severity(SeverityLevel.NORMAL)
    @Description("Os guias de Tic-Tac-Toe e Connect 4 estão ligados a partir da página.")
    @DisplayName("US5 - os guias publicados estão acessíveis")
    public void testPublishedGuidesAreListed() {
        userStory5Page.ticTacToeGuide.shouldBe(visible);
        userStory5Page.connect4Guide.shouldBe(visible);
        assertTrue(userStory5Page.hasGuide("Tic-Tac-Toe"));
        assertTrue(userStory5Page.hasGuide("Connect 4"));
    }

    /** Valida a ligação de retorno ao jogo Battleship. */
    @Test
    @Story("Voltar ao jogo a partir da documentação")
    @Severity(SeverityLevel.MINOR)
    @Description("O rodapé da documentação liga à página do jogo Battleship.")
    @DisplayName("US5 - o rodapé liga ao jogo Battleship")
    public void testFooterLinksToBattleship() {
        userStory5Page.battleshipFooterLink.shouldBe(visible);
        assertTrue(userStory5Page.hasBattleshipLink());
    }
}
