package iscteiul.ista.blackbattleship;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Page Test Class da User Story 6: posicionamento dos navios.
 *
 * <p>Valida que, depois de iniciada uma partida contra o robô, o tabuleiro de
 * preparação é apresentado com a frota colocada (17 células de navio:
 * 5 + 4 + 3 + 3 + 2).</p>
 */
public class UserStory6Test {

    private WebDriver driver;
    private UserStory6 userStory6;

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
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
        userStory6 = new UserStory6(driver);
        userStory6.openGame();
        userStory6.rejectCookies();
    }

    /** Fecha o navegador no fim de cada teste. */
    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /** Valida que a partida contra o robô abre o tabuleiro de preparação. */
    @Test
    @DisplayName("US6 - o tabuleiro de preparação é apresentado")
    public void testPlacementBoardIsShown() {
        userStory6.startGameAgainstRobot();

        assertEquals(2, userStory6.countBoards(),
                "Era esperado o tabuleiro do jogador e o do adversário.");
        assertTrue(userStory6.pageContains("Your boats"),
                "A secção 'Your boats' não está presente.");
    }

    /** Valida que a frota completa (17 células) fica colocada no tabuleiro. */
    @Test
    @DisplayName("US6 - a frota de 17 células fica colocada")
    public void testFleetIsPlaced() {
        userStory6.startGameAgainstRobot();

        assertEquals(UserStory6.FLEET_SIZE, userStory6.countShipCells(),
                "A frota colocada não tem o número de células esperado (5+4+3+3+2).");
    }

    /** Valida que os controlos de armamento estão disponíveis para o combate. */
    @Test
    @DisplayName("US6 - os controlos de armamento estão disponíveis")
    public void testWeaponControlsAreAvailable() {
        userStory6.startGameAgainstRobot();

        assertTrue(userStory6.pageContains("Attack your opponent"),
                "A secção de ataque ao adversário não está presente.");
        assertTrue(userStory6.countWeaponButtons() >= 1,
                "Não foram apresentados botões de arma.");
    }
}
