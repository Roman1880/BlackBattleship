import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

/**
 * Page Object da User Story 11.
 * Implementa a interação com a opção "Messaging" registada no .side.
 * Inclui também a recusa das cookies e o login.
 */
public class UserStory11 {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private static final String GAME_URL =
            "https://papergames.io/en/battleship";

    /** Credenciais do login (podem ser alteradas com -Dpapergames.email / -Dpapergames.password). */
    private static final String EMAIL =
            System.getProperty("papergames.email", "th1s1sab0tacc0unt@gmail.com");
    private static final String PASSWORD =
            System.getProperty("papergames.password", "qwe123!\"#");

    private final By doNotConsentButton = By.cssSelector(".fc-cta-do-not-consent");
    private final By loginButton = By.cssSelector(".btn-outline-dark");
    private final By loginEmailInput = By.cssSelector("app-login-form input[type=email]");
    private final By loginPasswordInput = By.cssSelector("app-login-form input[type=password]");
    private final By loginSubmitButton = By.cssSelector(
            "mat-dialog-container .w-100:nth-child(1) > .btn-secondary > .front");
    private final By loginDialog = By.cssSelector("mat-dialog-container");

    private final By messagingLink = By.xpath(
            "//a[.//span[contains(normalize-space(.), 'Messaging')]]"
          + " | //a[contains(normalize-space(.), 'Messaging')]"
          + " | //span[contains(normalize-space(.), 'Messaging')]"
    );

    /** Cria o Page Object associado ao navegador indicado. */
    public UserStory11(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    /** Abre a página principal do jogo. */
    public void openGame() {
        driver.get(GAME_URL);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
    }

    /** Aguarda pela opção "Messaging" e clica nela. */
    public void openMessaging() {
        wait.until(ExpectedConditions.elementToBeClickable(messagingLink)).click();
    }

    /** Verifica se a opção "Messaging" está visível antes da interação. */
    public boolean isMessagingVisible() {
        try {
            return wait.until(
                    ExpectedConditions.visibilityOfElementLocated(messagingLink)
            ).isDisplayed();
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    /**
     * Recusa as cookies ("Do not consent").
     * Se o aviso não aparecer em 10 s, segue em frente.
     */
    public void rejectCookies() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.elementToBeClickable(doNotConsentButton))
                    .click();
        } catch (org.openqa.selenium.TimeoutException e) {
            // aviso de cookies não apresentado: nada a recusar
        }
    }

    /** Abre o diálogo de login, preenche as credenciais e submete. */
    public void login() {
        wait.until(ExpectedConditions.elementToBeClickable(loginButton)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(loginEmailInput))
                .sendKeys(EMAIL);
        wait.until(ExpectedConditions.visibilityOfElementLocated(loginPasswordInput))
                .sendKeys(PASSWORD);
        ((JavascriptExecutor) driver).executeScript("window.scrollTo(0,0)");
        wait.until(ExpectedConditions.elementToBeClickable(loginSubmitButton)).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(loginDialog));
    }
}
