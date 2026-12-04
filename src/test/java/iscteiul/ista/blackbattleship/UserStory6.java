package iscteiul.ista.blackbattleship;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object Class da User Story 6: posicionamento dos navios no tabuleiro.
 *
 * <p>Ao iniciar uma partida contra o robô é pedido um nickname e, de seguida,
 * a frota é colocada automaticamente nas posições do tabuleiro "Your boats".
 * Esta classe encapsula o acesso a esse tabuleiro.</p>
 */
public class UserStory6 {
    /** Página do jogo Battleship. */
    public static final String GAME_URL = "https://papergames.io/en/battleship";

    /** Nickname usado nas partidas automatizadas. */
    public static final String NICKNAME = "Tester122669";

    /** Número de células ocupadas pela frota (5+4+3+3+2). */
    public static final int FLEET_SIZE = 17;

    private static final By ROBOT_BUTTON =
            By.xpath("//button[contains(normalize-space(.), 'Play vs robot')]");
    private static final By CONTINUE_BUTTON =
            By.xpath("//mat-dialog-container//button[contains(normalize-space(.), 'Continue')]");
    private static final By NICKNAME_FIELD = By.cssSelector("mat-dialog-container input");
    private static final By COOKIE_BUTTON = By.cssSelector(".fc-cta-do-not-consent");
    private static final By TABLES = By.cssSelector("table.table-board");
    private static final By CELLS = By.cssSelector("td[class*='cell-']");

    private final WebDriver driver;
    private final WebDriverWait wait;

    /** Aviso de cookies. */
    @FindBy(css = ".fc-cta-do-not-consent")
    private WebElement doNotConsentButton;

    /** Botão que inicia a partida contra o robô. */
    @FindBy(xpath = "//button[contains(normalize-space(.), 'Play vs robot')]")
    private WebElement playVsRobotButton;

    /** Tabuleiros apresentados durante a partida. */
    @FindBy(css = "table.table-board")
    private List<WebElement> boardList;

    /** Células ocupadas por navios da frota do jogador. */
    @FindBy(css = ".ship-cell")
    private List<WebElement> shipCellList;

    /** Botões de arma/navio disponíveis. */
    @FindBy(css = ".weapon-button")
    private List<WebElement> weaponButtonList;

    /**
     * @param driver instância do WebDriver já configurada
     */
    public UserStory6(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(25));
        PageFactory.initElements(driver, this);
    }

    /** Abre a página do jogo. */
    public void openGame() {
        driver.get(GAME_URL);
    }


    /** Recusa o aviso de cookies, se estiver presente. */
    public void rejectCookies() {
        CookieBanner.reject(driver);
    }

    /**
     * Inicia uma partida contra o robô e espera pelo tabuleiro.
     *
     * <p>Caso o diálogo de nickname apareça (primeira sessão do perfil do
     * Chrome), o nickname é preenchido antes de continuar.</p>
     */
    public void startGameAgainstRobot() {
        RuntimeException ultimaFalha = null;
        for (int tentativa = 1; tentativa <= 4; tentativa++) {
            try {
                driver.get(GAME_URL);
                driver.manage().deleteAllCookies();
                driver.get(GAME_URL);
                rejectCookies();
                wait.until(ExpectedConditions.presenceOfElementLocated(ROBOT_BUTTON));
                CookieBanner.remove(driver);
                CookieBanner.click(driver, ROBOT_BUTTON);
                try {
                    WebElement nickname = new WebDriverWait(driver, Duration.ofSeconds(8))
                            .until(ExpectedConditions.presenceOfElementLocated(NICKNAME_FIELD));
                    CookieBanner.remove(driver);
                    nickname.sendKeys(NICKNAME);
                    CookieBanner.click(driver, CONTINUE_BUTTON);
                } catch (TimeoutException semDialogo) {
                    // a sessão já tem nickname guardado
                }
                wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(CELLS, 100));
                return;
            } catch (RuntimeException falha) {
                ultimaFalha = falha;
                CookieBanner.remove(driver);
            }
        }
        throw ultimaFalha;
    }

    /**
     * @return número de tabuleiros visíveis na partida
     */
    public int countBoards() {
        return driver.findElements(TABLES).size();
    }

    /**
     * @return número de células ocupadas pela frota do jogador
     */
    public int countShipCells() {
        return driver.findElements(By.cssSelector(".ship-cell")).size();
    }

    /**
     * @return número de botões de arma disponíveis
     */
    public int countWeaponButtons() {
        return driver.findElements(By.cssSelector(".weapon-button")).size();
    }

    /**
     * Verifica se o texto indicado está visível na página.
     *
     * @param text texto a procurar
     * @return {@code true} se o texto estiver presente
     */
    public boolean pageContains(String text) {
        return driver.getPageSource().contains(text);
    }

    /**
     * @return {@code true} se o URL atual corresponder a uma sala de jogo
     */
    public boolean isInGameRoom() {
        return driver.getCurrentUrl().contains("/r/");
    }
}
