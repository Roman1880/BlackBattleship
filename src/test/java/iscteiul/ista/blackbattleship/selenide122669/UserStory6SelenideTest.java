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
import iscteiul.ista.blackbattleship.selenide122669.pages.UserStory6Page;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.closeWebDriver;
import static com.codeborne.selenide.Selenide.page;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes de aceitação com Selenide para a User Story 6: posicionamento dos navios.
 */
@Epic("Parte 2 - Automatização com Selenide")
@Feature("US6 - Posicionamento dos navios")
public class UserStory6SelenideTest {

    private UserStory6Page userStory6Page;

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
        userStory6Page = page(UserStory6Page.class);
        userStory6Page.openGame();
        userStory6Page.rejectCookies();
        userStory6Page.startGameAgainstRobot();
    }

    /** Fecha o navegador no fim de cada teste. */
    @AfterEach
    public void tearDown() {
        closeWebDriver();
    }

    /** Valida que o tabuleiro de preparação é apresentado. */
    @Test
    @Story("Preparação da partida")
    @Severity(SeverityLevel.CRITICAL)
    @Description("A partida contra o robô abre com o tabuleiro do jogador e o do adversário.")
    @DisplayName("US6 - o tabuleiro de preparação é apresentado")
    public void testPlacementBoardIsShown() {
        userStory6Page.boards.shouldHave(CollectionCondition.size(2));
        $("body").shouldHave(text("Your boats"));
        assertEquals(2, userStory6Page.countBoards());
    }

    /** Valida que a frota completa fica colocada no tabuleiro. */
    @Test
    @Story("Colocação da frota")
    @Severity(SeverityLevel.CRITICAL)
    @Description("A frota é colocada automaticamente e ocupa 17 células (5+4+3+3+2).")
    @DisplayName("US6 - a frota de 17 células fica colocada")
    public void testFleetIsPlaced() {
        userStory6Page.shipCells.shouldHave(CollectionCondition.size(UserStory6Page.FLEET_SIZE));
        assertEquals(UserStory6Page.FLEET_SIZE, userStory6Page.countShipCells());
    }

    /** Valida que os controlos de armamento estão disponíveis. */
    @Test
    @Story("Controlos de combate")
    @Severity(SeverityLevel.NORMAL)
    @Description("A secção de ataque apresenta os botões de arma necessários ao combate.")
    @DisplayName("US6 - os controlos de armamento estão disponíveis")
    public void testWeaponControlsAreAvailable() {
        $("body").shouldHave(text("Attack your opponent"));
        assertTrue(userStory6Page.countWeaponButtons() >= 1);
        userStory6Page.weaponButtons.first().shouldBe(visible);
    }
}
