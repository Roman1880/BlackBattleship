package iscteiul.ista.blackbattleship.selenide122669;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.selenide.AllureSelenide;
import iscteiul.ista.blackbattleship.selenide122669.pages.UserStory7Page;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.closeWebDriver;
import static com.codeborne.selenide.Selenide.page;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes de aceitação com Selenide para a User Story 7: disparar contra o adversário.
 */
@Epic("Parte 2 - Automatização com Selenide")
@Feature("US7 - Disparar contra o adversário")
public class UserStory7SelenideTest {

    private UserStory7Page userStory7Page;

    /** Configura o Selenide e liga-o ao relatório Allure. */
    @BeforeAll
    public static void setUpAll() {
        Configuration.browser = "chrome";
        Configuration.headless = Boolean.getBoolean("headless");
        Configuration.browserSize = "1280x800";
        Configuration.timeout = 20000;
        Configuration.pageLoadStrategy = "eager";
        SelenideLogger.addListener("AllureSelenide", new AllureSelenide());
    }

    /** Entra numa partida contra o robô antes de cada teste. */
    @BeforeEach
    public void setUp() {
        userStory7Page = page(UserStory7Page.class);
        userStory7Page.openGame();
        userStory7Page.rejectCookies();
        userStory7Page.startGameAgainstRobot();
    }

    /** Fecha o navegador no fim de cada teste. */
    @AfterEach
    public void tearDown() {
        closeWebDriver();
    }

    /** Valida que o tabuleiro adversário está disponível para disparar. */
    @Test
    @Story("Identificar o tabuleiro adversário")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Durante a partida é apresentado o tabuleiro do adversário com células clicáveis.")
    @DisplayName("US7 - o tabuleiro adversário está disponível")
    public void testOpponentBoardIsAvailable() {
        userStory7Page.boards.shouldHave(CollectionCondition.size(2));
        $("body").shouldHave(text("Attack your opponent"));
        userStory7Page.opponentCells().shouldHave(CollectionCondition.sizeGreaterThan(0));
        assertTrue(userStory7Page.hasTwoBoards());
    }

    /** Valida que um disparo altera o estado da célula atingida. */
    @Test
    @Story("Disparar contra o adversário")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Clicar numa célula do tabuleiro adversário altera o estado dessa célula.")
    @DisplayName("US7 - disparar altera o estado da célula")
    public void testFiringChangesCellState() {
        String before = userStory7Page.fireAtOpponentCell();
        String after = userStory7Page.opponentCellHtml();

        assertFalse(before.equals(after),
                "O disparo não produziu qualquer alteração na célula atingida.");
        assertTrue(userStory7Page.isCellMarked(55),
                "A célula atingida não ficou marcada como água nem navio atingido.");
    }
}
