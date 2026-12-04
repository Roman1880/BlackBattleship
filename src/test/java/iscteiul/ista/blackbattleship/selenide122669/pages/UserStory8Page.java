package iscteiul.ista.blackbattleship.selenide122669.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import iscteiul.ista.blackbattleship.CookieBanner;
import org.openqa.selenium.support.FindBy;

import java.time.Duration;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.interactions.Actions;

import static com.codeborne.selenide.Condition.clickable;
import static com.codeborne.selenide.Condition.interactable;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.executeJavaScript;
import static com.codeborne.selenide.Selenide.open;

/**
 * Page Object (Selenide) da User Story 8: criação de campeonatos.
 *
 * <p>A criação efetiva de um campeonato exige autenticação; o teste verifica
 * o formulário e o pedido de início de sessão, sem criar campeonatos reais.</p>
 */
public class UserStory8Page {

    /** Página de criação de campeonatos de Battleship. */
    public static final String CREATE_TOURNAMENT_URL =
            "https://papergames.io/en/t/create-tournament?game=Battleships";

    /** Nome usado nos campeonatos indicados pelos testes. */
    public static final String TOURNAMENT_NAME = "Torneio 122669";

    /** Campo com o nome do campeonato. */
    @FindBy(css = "#tf-name")
    public SelenideElement nameField;

    /** Botão "Create and share". */
    @FindBy(css = ".tf__cta-btn")
    public SelenideElement createButton;

    /** Diálogos modais da aplicação. */
    @FindBy(css = "mat-dialog-container")
    public ElementsCollection dialogs;

    /** Abre a página de criação de campeonatos. */
    public void openCreateTournament() {
        open(CREATE_TOURNAMENT_URL);
        nameField.shouldBe(visible);
    }

    /**
     * @return {@code true} se o formulário de criação estiver visível
     */
    public boolean isFormVisible() {
        return nameField.isDisplayed() && createButton.isDisplayed();
    }

    /**
     * @return texto do botão de criação
     */
    public String createButtonText() {
        return createButton.getText().trim();
    }

    /**
     * Preenche o nome do campeonato.
     *
     * @param name nome a introduzir
     */
    public void fillTournamentName(String name) {
        nameField.shouldBe(visible, Duration.ofSeconds(15));
        CookieBanner.remove(WebDriverRunner.getWebDriver());
        try {
            new Actions(WebDriverRunner.getWebDriver())
                    .moveToElement(nameField.getWrappedElement())
                    .pause(Duration.ofMillis(200))
                    .click()
                    .sendKeys(name)
                    .perform();
        } catch (RuntimeException cliqueInterceptado) {
            executeJavaScript("arguments[0].value = arguments[1];"
                    + "arguments[0].setAttribute('value', arguments[1]);"
                    + "arguments[0].dispatchEvent(new Event('input', {bubbles: true}));"
                    + "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));",
                    nameField, name);
        }
    }

    /** Submete o formulário de criação. */
    public void submitTournament() {
        CookieBanner.remove(WebDriverRunner.getWebDriver());
        createButton.shouldBe(visible, Duration.ofSeconds(20));
        executeJavaScript("arguments[0].click();", createButton);
    }

    /**
     * Verifica se a submissão pediu autenticação.
     *
     * @return {@code true} se o diálogo de início de sessão aparecer
     */
    public boolean isLoginRequested() {
        try {
            SelenideElement dialog = dialogs.first().shouldBe(visible, Duration.ofSeconds(20));
            String text = dialog.getText();
            return text.contains("Continue with")
                    || text.contains("Welcome back")
                    || text.contains("Sign in")
                    || text.contains("Log in");
        } catch (RuntimeException semDialogo) {
            return false;
        }
    }
}
