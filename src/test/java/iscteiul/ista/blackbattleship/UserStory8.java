package iscteiul.ista.blackbattleship;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.interactions.Actions;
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
 * Page Object Class da User Story 8: criar um campeonato de Battleship.
 *
 * <p>A página de criação de campeonatos permite indicar o nome do campeonato e
 * partilhá-lo. A criação efetiva exige uma conta autenticada, pelo que a
 * submissão do formulário abre o diálogo de autenticação.</p>
 */
public class UserStory8 {

    /** Página de criação de campeonatos de Battleship. */
    public static final String CREATE_TOURNAMENT_URL =
            "https://papergames.io/en/t/create-tournament?game=Battleships";

    /** Nome usado nos campeonatos criados pelos testes. */
    public static final String TOURNAMENT_NAME = "Torneio 122669";

    private static final By NAME_FIELD = By.cssSelector("#tf-name");
    private static final By CREATE_BUTTON = By.cssSelector(".tf__cta-btn");
    private static final By DIALOGS = By.cssSelector("mat-dialog-container");

    private final WebDriver driver;
    private final WebDriverWait wait;

    /** Campo com o nome do campeonato. */
    @FindBy(css = "#tf-name")
    private WebElement tournamentNameField;

    /** Botão "Create and share" do formulário. */
    @FindBy(css = ".tf__cta-btn")
    private WebElement createButton;

    /** Diálogos modais apresentados pela aplicação. */
    @FindBy(css = "mat-dialog-container")
    private List<WebElement> dialogList;

    /**
     * @param driver instância do WebDriver já configurada
     */
    public UserStory8(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(25));
        PageFactory.initElements(driver, this);
    }

    /** Abre a página de criação de campeonatos. */
    public void openCreateTournament() {
        driver.get(CREATE_TOURNAMENT_URL);
        wait.until(ExpectedConditions.presenceOfElementLocated(NAME_FIELD));
    }

    /**
     * @return {@code true} se o formulário de criação estiver visível
     */
    public boolean isFormVisible() {
        return !driver.findElements(NAME_FIELD).isEmpty()
                && !driver.findElements(CREATE_BUTTON).isEmpty();
    }

    /**
     * @return texto do botão de criação (ex.: "Create and share")
     */
    public String createButtonText() {
        return driver.findElement(CREATE_BUTTON).getText().trim();
    }

    /**
     * @return nome do jogo associado ao campeonato, tal como apresentado na página
     */
    public String gameName() {
        return driver.getPageSource().contains("Battleship") ? "Battleship" : "";
    }

    /**
     * Preenche o nome do campeonato.
     *
     * @param name nome a introduzir
     */
    public void fillTournamentName(String name) {
        WebElement field = wait.until(ExpectedConditions.elementToBeClickable(NAME_FIELD));
        field.clear();
        field.sendKeys(name);
    }

    /** Submete o formulário de criação do campeonato. */
    public void submitTournament() {
        for (int tentativa = 1; tentativa <= 2; tentativa++) {
            garantirNomePreenchido();
            CookieBanner.remove(driver);
            CookieBanner.click(driver, CREATE_BUTTON);
            try {
                wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(DIALOGS, 0));
                return;
            } catch (TimeoutException semDialogo) {
                // o Angular não registou o nome; volta a escrever e a submeter
            }
        }
    }

    /**
     * Garante que o nome está escrito e que o Angular registou o valor.
     *
     * <p>O {@code sendKeys} pode deixar o valor apenas no DOM, sem atualizar o
     * modelo do Angular; nesse caso o botão de criação não reage. Por isso o
     * valor é confirmado e os eventos {@code input}/{@code change} são emitidos.</p>
     */
    private void garantirNomePreenchido() {
        WebElement campo = wait.until(ExpectedConditions.elementToBeClickable(NAME_FIELD));
        if (!TOURNAMENT_NAME.equals(campo.getAttribute("value"))) {
            campo.clear();
            new Actions(driver).moveToElement(campo).click().sendKeys(TOURNAMENT_NAME).perform();
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].dispatchEvent(new Event('input', {bubbles: true}));"
                            + "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));",
                    campo);
        }
    }

    /**
     * Verifica se a submissão do formulário pediu autenticação.
     *
     * @return {@code true} se o diálogo de início de sessão estiver visível
     */
    public boolean isLoginRequested() {
        try {
            wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(DIALOGS, 0));
            String text = driver.findElement(DIALOGS).getText();
            return text.contains("Continue with")
                    || text.contains("Welcome back")
                    || text.contains("Sign in")
                    || text.contains("Log in")
                    || !driver.findElements(By.cssSelector(
                            "mat-dialog-container input[type='email'], #email")).isEmpty();
        } catch (TimeoutException semDialogo) {
            return false;
        }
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
}
