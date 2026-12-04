package iscteiul.ista.blackbattleship;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object Class da User Story 7: disparar contra o tabuleiro adversário.
 *
 * <p>Durante a partida o jogador tem dois tabuleiros: o seu ("Your boats") e o
 * do adversário ("Attack your opponent!"). Disparar consiste em clicar numa
 * célula do segundo tabuleiro, o que altera o estado dessa célula (água ou
 * navio atingido).</p>
 */
public class UserStory7 {
    /** Página do jogo Battleship. */
    public static final String GAME_URL = "https://papergames.io/en/battleship";

    /** Nickname usado nas partidas automatizadas. */
    public static final String NICKNAME = "Tester122669";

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

    /** Botão de confirmação do nickname. */
    @FindBy(xpath = "//mat-dialog-container//button[contains(normalize-space(.), 'Continue')]")
    private WebElement continueButton;

    /**
     * @param driver instância do WebDriver já configurada
     */
    public UserStory7(WebDriver driver) {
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

    /** Inicia uma partida contra o robô e espera pelos dois tabuleiros. */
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
     * Devolve as células do tabuleiro do adversário.
     *
     * @return lista de células do segundo tabuleiro
     */
    public List<WebElement> opponentCells() {
        return opponentBoard().findElements(CELLS);
    }

    /**
     * Devolve o tabuleiro do adversário (o que tem id {@code board_ai-...}).
     *
     * @return elemento {@code table.table-board} do adversário
     */
    public WebElement opponentBoard() {
        List<WebElement> boards = driver.findElements(TABLES);
        for (WebElement board : boards) {
            String id = board.getAttribute("id");
            if (id != null && id.startsWith("board_ai")) {
                return board;
            }
        }
        return boards.get(boards.size() - 1);
    }

    /**
     * Dispara contra a célula indicada do tabuleiro adversário.
     *
     * <p>É usado {@link Actions} (e não {@code WebElement.click()}) porque a
     * aplicação só reage a eventos de rato reais: com um clique sintético a
     * célula não muda de estado. Depois do disparo a célula passa a conter um
     * {@code <svg>} com a classe {@code no-hit} (água) ou {@code hit} (navio
     * atingido).</p>
     *
     * @param index índice da célula (0-based) no tabuleiro adversário
     * @return HTML da célula antes do disparo
     */
    public String fireAt(int index) {
        CookieBanner.remove(driver);
        esperarVezDeJogar();
        WebElement target = opponentCells().get(index);
        String before = target.getAttribute("outerHTML");
        TimeoutException ultimoErro = null;
        for (int tentativa = 1; tentativa <= 3; tentativa++) {
            new Actions(driver).moveToElement(target).pause(Duration.ofMillis(300)).click().perform();
            try {
                wait.until(d -> !before.equals(opponentCells().get(index).getAttribute("outerHTML")));
                return before;
            } catch (TimeoutException disparoIgnorado) {
                ultimoErro = disparoIgnorado;
                esperarVezDeJogar();
            }
        }
        throw ultimoErro;
    }

    /**
     * Espera que seja a vez do jogador disparar.
     *
     * <p>A partida só aceita disparos quando a mensagem "It's your turn" está
     * apresentada; sem esta espera o clique pode ser ignorado pela aplicação.</p>
     */
    private void esperarVezDeJogar() {
        try {
            wait.until(ExpectedConditions.or(
                    ExpectedConditions.textToBePresentInElementLocated(By.tagName("body"), "your turn"),
                    ExpectedConditions.textToBePresentInElementLocated(By.tagName("body"), "Your turn")));
        } catch (TimeoutException semVez) {
            return;
        }
    }

    /**
     * @param index índice da célula (0-based) no tabuleiro adversário
     * @return {@code true} se a célula já tiver sido atingida (marcada)
     */
    public boolean isCellMarked(int index) {
        String html = opponentCells().get(index).getAttribute("outerHTML");
        return html.contains("no-hit") || html.contains("hit");
    }

    /**
     * Dispara contra a primeira célula do tabuleiro adversário.
     *
     * @return classe CSS da célula antes do disparo
     */
    public String fireAtOpponentCell() {
        return fireAt(55);
    }

    /**
     * @return HTML atual da primeira célula do tabuleiro adversário
     */
    public String opponentCellHtml() {
        return opponentCells().get(55).getAttribute("outerHTML");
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
     * @return {@code true} se os dois tabuleiros estiverem presentes
     */
    public boolean hasTwoBoards() {
        return driver.findElements(By.cssSelector("table.table-board")).size() >= 2;
    }
}
