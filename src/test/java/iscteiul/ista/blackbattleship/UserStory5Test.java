package iscteiul.ista.blackbattleship;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Page Test Class da User Story 5: aceder aos guias e instruções do jogo.
 *
 * <p>Valida que a página de documentação abre corretamente e que os guias
 * publicados ficam acessíveis a partir dela.</p>
 */
public class UserStory5Test {

    private WebDriver driver;
    private UserStory5 userStory5;

    /** Abre o Chrome e prepara o Page Object antes de cada teste. */
    @BeforeEach
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        if (Boolean.getBoolean("headless")) {
            options.addArguments("--headless=new", "--window-size=1280,800", "--disable-gpu");
        }
        driver = new ChromeDriver(options);
        if (!Boolean.getBoolean("headless")) {
            driver.manage().window().maximize();
        }
        userStory5 = new UserStory5(driver);
    }

    /** Fecha o navegador no fim de cada teste. */
    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /**
     * Verifica que a página de guias abre e apresenta o título e o cabeçalho
     * esperados.
     */
    @Test
    @DisplayName("US5 - a página de guias abre com o conteúdo esperado")
    public void testGuidesPageOpens() {
        userStory5.openGuides();

        assertTrue(userStory5.getPageTitle().contains("Game Guides"),
                "O título da página não contém 'Game Guides'.");
        assertEquals(UserStory5.PAGE_HEADING, userStory5.getHeadingText(),
                "O cabeçalho da página de guias não é o esperado.");
    }

    /**
     * Verifica que os guias publicados estão ligados a partir da página de
     * documentação.
     */
    @Test
    @DisplayName("US5 - os guias publicados estão acessíveis")
    public void testPublishedGuidesAreListed() {
        userStory5.openGuides();

        assertTrue(userStory5.hasGuide("Tic-Tac-Toe"),
                "O guia de Tic-Tac-Toe não está publicado.");
        assertTrue(userStory5.hasGuide("Connect 4"),
                "O guia de Connect 4 não está publicado.");
    }

    /**
     * Verifica que a documentação encaminha o utilizador para o jogo
     * Battleship.
     */
    @Test
    @DisplayName("US5 - o rodapé liga ao jogo Battleship")
    public void testFooterLinksToBattleship() {
        userStory5.openGuides();

        assertTrue(userStory5.hasBattleshipLink(),
                "O rodapé da documentação não liga ao jogo Battleship.");
    }
}
