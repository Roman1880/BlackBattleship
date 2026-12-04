package iscteiul.ista.blackbattleship.selenide87711.pages;

import com.codeborne.selenide.SelenideElement;
import org.openqa.selenium.support.FindBy;

import java.time.Duration;

import static com.codeborne.selenide.Condition.disappear;
import static com.codeborne.selenide.Condition.enabled;
import static com.codeborne.selenide.Condition.exist;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.executeJavaScript;
import static com.codeborne.selenide.Selenide.open;

/**
 * Page Object da User Story 11 (Selenide, Page Factory).
 * Implementa a interação com a opção "Messaging".
 * Inclui também a recusa das cookies e o login.
 */
public class UserStory11Page {

    private static final String GAME_URL =
            "https://papergames.io/en/battleship";

    /** Credenciais do login (podem ser alteradas com -Dpapergames.email / -Dpapergames.password). */
    private static final String EMAIL =
            System.getProperty("papergames.email", "th1s1sab0tacc0unt@gmail.com");
    private static final String PASSWORD =
            System.getProperty("papergames.password", "qwe123!\"#");

    // ---- cookies e login ----
    @FindBy(css = ".fc-cta-do-not-consent")
    private SelenideElement doNotConsentButton;

    @FindBy(css = ".btn-outline-dark")
    private SelenideElement loginButton;

    @FindBy(css = "mat-dialog-container")
    private SelenideElement loginDialog;

    @FindBy(css = "app-login-form input[type=email]")
    private SelenideElement loginEmailInput;

    @FindBy(css = "app-login-form input[type=password]")
    private SelenideElement loginPasswordInput;

    @FindBy(css = "mat-dialog-container .w-100:nth-child(1) > .btn-secondary > .front")
    private SelenideElement loginSubmitButton;

    // ---- elementos desta User Story ----
    @FindBy(xpath = "//a[.//span[contains(normalize-space(.), 'Messaging')]]"
            + " | //a[contains(normalize-space(.), 'Messaging')]"
            + " | //span[contains(normalize-space(.), 'Messaging')]")
    private SelenideElement messagingLink;

    /** Abre a página principal do jogo. */
    public void openGame() {
        open(GAME_URL);
        $("body").should(exist);
    }

    /**
     * Recusa as cookies ("Do not consent").
     * Se o aviso não aparecer em 10 s, segue em frente.
     */
    public void rejectCookies() {
        try {
            doNotConsentButton.shouldBe(visible, Duration.ofSeconds(10)).click();
        } catch (AssertionError e) {
            // aviso de cookies não apresentado: nada a recusar
        }
    }

    /** Abre o diálogo de login, preenche as credenciais e submete. */
    public void login() {
        loginButton.shouldBe(visible).click();
        loginEmailInput.shouldBe(visible).setValue(EMAIL);
        loginPasswordInput.shouldBe(visible).setValue(PASSWORD);
        executeJavaScript("window.scrollTo(0,0)");
        loginSubmitButton.shouldBe(visible).click();
        loginDialog.should(disappear);
    }

    /** Aguarda pela opção "Messaging" e clica nela. */
    public void openMessaging() {
        messagingLink.shouldBe(visible, enabled).click();
    }

    /** Verifica se a opção "Messaging" está visível antes da interação. */
    public boolean isMessagingVisible() {
        try {
            messagingLink.shouldBe(visible);
            return true;
        } catch (AssertionError e) {
            return false;
        }
    }
}
