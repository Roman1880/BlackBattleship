package iscteiul.ista.blackbattleship;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Page Test Class da User Story 7: disparar contra o tabuleiro adversário.
 *
 * <p>Valida que, durante uma partida, o tabuleiro adversário está disponível e
 * que um disparo altera o estado da célula atingida.</p>
 */
public class UserStory7Test {

    private WebDriver driver;
    private UserStory7 userStory7;

    /** Abre o Chrome e entra na partida antes de cada teste. */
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
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
        userStory7 = new UserStory7(driver);
        userStory7.openGame();
        userStory7.rejectCookies();
        userStory7.startGameAgainstRobot();
    }

    /** Fecha o navegador no fim de cada teste. */
    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /** Valida que o tabuleiro adversário está disponível para disparar. */
    @Test
    @DisplayName("US7 - o tabuleiro adversário está disponível")
    public void testOpponentBoardIsAvailable() {
        assertTrue(userStory7.hasTwoBoards(),
                "Era esperado o tabuleiro do jogador e o do adversário.");
        assertTrue(userStory7.pageContains("Attack your opponent"),
                "A secção de ataque ao adversário não está presente.");
        assertFalse(userStory7.opponentCells().isEmpty(),
                "O tabuleiro adversário não tem células clicáveis.");
    }

    /** Valida que disparar altera o estado da célula atingida. */
    @Test
    @DisplayName("US7 - disparar altera o estado da célula")
    public void testFiringChangesCellState() {
        String before = userStory7.fireAtOpponentCell();
        String after = userStory7.opponentCellHtml();

        assertFalse(before.equals(after),
                "O disparo não produziu qualquer alteração na célula atingida.");
        assertTrue(userStory7.isCellMarked(55),
                "A célula atingida não ficou marcada como água (no-hit) nem navio atingido (hit).");
    }
}
