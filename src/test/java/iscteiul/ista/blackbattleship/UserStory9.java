import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

/**
 * Page Object da User Story 9.
 * Implementa a navegação para a área "My tournaments".
 *
 * O localizador é baseado no texto e no href alternativo registado
 * no ficheiro TestSuite_87711.side.
 * Inclui também a recusa das cookies e o login.
 */
public class UserStory9 {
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

    private final By myTournamentsLink = By.xpath(
            "//a[contains(@href, '/en/t/my-tournaments')]"
          + " | //a[.//span[contains(normalize-space(.), 'My tournaments')]]"
          + " | //span[contains(normalize-space(.), 'My tournaments')]"
    );

    /** Cria o Page Object associado ao navegador indicado. */
    public UserStory9(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    /** Abre a página principal do jogo. */
    public void openGame() {
        driver.get(GAME_URL);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
    }

    /** Clica na ligação "My tournaments". */
    public void openMyTournaments() {
        wait.until(ExpectedConditions.elementToBeClickable(myTournamentsLink)).click();
    }

    /** Aguarda até que o endereço indique a área dos torneios. */
    public boolean isMyTournamentsPageOpen() {
        try {
            return wait.until(ExpectedConditions.urlContains("/en/t/my-tournaments"));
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
