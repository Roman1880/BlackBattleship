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
import static com.codeborne.selenide.Selenide.webdriver;
import static com.codeborne.selenide.WebDriverConditions.urlContaining;

/**
 * Page Object da User Story 10 (Selenide, Page Factory).
 * Reproduz a sequência para aceder às opções Remove ads, Pricing e API.
 * Inclui também a recusa das cookies e o login.
 */
public class UserStory10Page {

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
    @FindBy(xpath = "//a[contains(normalize-space(.), 'Remove ads')]"
            + " | //a[contains(@href, '/en/pricing/plus')]")
    private SelenideElement removeAdsLink;

    @FindBy(css = ".fa-angles-right")
    private SelenideElement sidebarToggle;

    @FindBy(xpath = "//a[.//span[contains(normalize-space(.), 'Pricing')]]"
            + " | //a[contains(normalize-space(.), 'Pricing')]")
    private SelenideElement pricingLink;

    @FindBy(xpath = "//a[contains(@href, '/en/pricing/games-as-a-service')]"
            + " | //a[normalize-space(.)='API']")
    private SelenideElement apiLink;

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

    /** Seleciona a ligação "Remove ads". */
    public void clickRemoveAds() {
        removeAdsLink.shouldBe(visible, enabled).click();
    }

    /**
     * Abre ou fecha a barra lateral através do respetivo controlo.
     * O mesmo controlo foi gravado duas vezes no ficheiro .side.
     */
    public void toggleSidebar() {
        sidebarToggle.shouldBe(visible, enabled).click();
    }

    /** Seleciona a opção "Pricing" na barra lateral. */
    public void clickPricing() {
        pricingLink.shouldBe(visible, enabled).click();
    }

    /** Seleciona a opção "API". */
    public void clickApi() {
        apiLink.shouldBe(visible, enabled).click();
    }

    /** Indica se o endereço atual corresponde à página de API. */
    public boolean isApiPageOpen() {
        try {
            webdriver().shouldHave(urlContaining("/en/pricing/games-as-a-service"),
                    Duration.ofSeconds(20));
            return true;
        } catch (AssertionError e) {
            return false;
        }
    }
}
