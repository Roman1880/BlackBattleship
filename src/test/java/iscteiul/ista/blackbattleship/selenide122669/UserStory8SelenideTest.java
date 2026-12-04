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
import iscteiul.ista.blackbattleship.selenide122669.pages.UserStory8Page;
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
 * Testes de aceitação com Selenide para a User Story 8: criação de campeonatos.
 *
 * <p>Os testes não criam campeonatos reais, para que a bateria possa ser
 * executada repetidamente sem efeitos secundários: validam o formulário e o
 * pedido de autenticação necessário à criação.</p>
 */
@Epic("Parte 2 - Automatização com Selenide")
@Feature("US8 - Criar campeonato")
public class UserStory8SelenideTest {

    private UserStory8Page userStory8Page;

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

    /** Abre a página de criação de campeonatos antes de cada teste. */
    @BeforeEach
    public void setUp() {
        userStory8Page = page(UserStory8Page.class);
        userStory8Page.openCreateTournament();
    }

    /** Fecha o navegador no fim de cada teste. */
    @AfterEach
    public void tearDown() {
        closeWebDriver();
    }

    /** Valida que o formulário de criação é apresentado. */
    @Test
    @Story("Abrir o formulário de campeonato")
    @Severity(SeverityLevel.CRITICAL)
    @Description("A página de criação apresenta o nome do campeonato, o jogo e o botão de criação.")
    @DisplayName("US8 - o formulário de criação de campeonato é apresentado")
    public void testCreateTournamentFormIsShown() {
        userStory8Page.nameField.shouldBe(visible);
        userStory8Page.createButton.shouldBe(visible).shouldHave(text("Create and share"));
        $("body").shouldHave(text("Battleship"));
        assertEquals("Create and share", userStory8Page.createButtonText());
    }

    /** Valida que o nome do campeonato pode ser indicado. */
    @Test
    @Story("Indicar o nome do campeonato")
    @Severity(SeverityLevel.NORMAL)
    @Description("O nome introduzido fica registado no campo do formulário.")
    @DisplayName("US8 - o nome do campeonato pode ser indicado")
    public void testTournamentNameCanBeFilled() {
        userStory8Page.fillTournamentName(UserStory8Page.TOURNAMENT_NAME);

        assertEquals(UserStory8Page.TOURNAMENT_NAME, userStory8Page.nameField.getValue(),
                "O nome introduzido não ficou registado no formulário.");
    }

    /** Valida que a criação do campeonato exige autenticação. */
    @Test
    @Story("Submeter o campeonato")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Submeter o formulário abre o diálogo de autenticação, necessário à criação.")
    @DisplayName("US8 - a criação do campeonato exige autenticação")
    public void testCreationRequiresAuthentication() {
        userStory8Page.fillTournamentName(UserStory8Page.TOURNAMENT_NAME);
        userStory8Page.submitTournament();

        assertTrue(userStory8Page.isLoginRequested(),
                "Era esperado o pedido de autenticação antes de criar o campeonato.");
    }
}
