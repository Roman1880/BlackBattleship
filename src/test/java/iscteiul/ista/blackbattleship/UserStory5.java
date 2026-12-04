package iscteiul.ista.blackbattleship;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object da User Story 5: aceder aos guias e instruções do jogo.
 *
 * <p>A página de documentação é estática (Docusaurus) e não exige autenticação,
 * pelo que os localizadores abaixo são estáveis e não dependem do estado da
 * aplicação Angular do jogo.</p>
 *
 * <p>Nota de teste: à data da execução, a página "Game Guides" lista apenas os
 * guias de Connect 4 e Tic-Tac-Toe. O guia de Batalha Naval ainda não existe,
 * pelo que este Page Object valida a página e os guias publicados, em vez de
 * procurar um guia de Battleship inexistente.</p>
 */
public class UserStory5 {

    /** Endereço da página de guias do jogo. */
    public static final String GUIDES_URL = "https://papergames.io/docs/game-guides/";

    /** Título apresentado no cabeçalho da página. */
    public static final String PAGE_HEADING = "Game Guides";

    private final WebDriver driver;
    private final WebDriverWait wait;

    /** Cabeçalho principal (h1) da página de guias. */
    @FindBy(css = "h1")
    public WebElement pageHeading;

    /** Ligação para o guia de Tic-Tac-Toe. */
    @FindBy(css = "a[href='/docs/game-guides/tic-tac-toe/']")
    public WebElement ticTacToeGuideLink;

    /** Ligação para o guia de Connect 4. */
    @FindBy(css = "a[href='/docs/game-guides/connect4/']")
    public WebElement connect4GuideLink;

    /** Ligação para o jogo Battleship no rodapé da documentação. */
    @FindBy(css = "footer a[href='https://papergames.io/en/battleship']")
    public WebElement battleshipFooterLink;

    /**
     * Cria o Page Object e inicializa os elementos anotados com {@code @FindBy}.
     *
     * @param driver instância do WebDriver utilizada no teste
     */
    public UserStory5(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        PageFactory.initElements(driver, this);
    }

    /** Abre a página de guias e espera pelo cabeçalho principal. */
    public void openGuides() {
        driver.get(GUIDES_URL);
        wait.until(ExpectedConditions.visibilityOf(pageHeading));
    }

    /** @return o título do documento aberto no navegador */
    public String getPageTitle() {
        return driver.getTitle();
    }

    /** @return o texto do cabeçalho principal da página */
    public String getHeadingText() {
        return pageHeading.getText();
    }

    /**
     * Verifica se um guia está publicado na página.
     *
     * @param guideName nome do guia, por exemplo {@code "Tic-Tac-Toe"} ou {@code "Connect 4"}
     * @return {@code true} se existir uma ligação visível com esse texto
     */
    public boolean hasGuide(String guideName) {
        return !driver.findElements(
                org.openqa.selenium.By.xpath(
                        "//a[contains(normalize-space(.), '" + guideName + "')]"))
                .isEmpty();
    }

    /**
     * Verifica se o rodapé aponta para a página do jogo Battleship.
     *
     * @return {@code true} se a ligação existir e for apresentada
     */
    public boolean hasBattleshipLink() {
        return battleshipFooterLink.isDisplayed()
                && battleshipFooterLink.getAttribute("href")
                        .equals("https://papergames.io/en/battleship");
    }
}
