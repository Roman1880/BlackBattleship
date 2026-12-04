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
 * Page Test Class da User Story 8: criar um campeonato de Battleship.
 *
 * <p>Valida o formulário de criação de campeonatos (nome do campeonato, jogo
 * associado e botão "Create and share") e que a criação efetiva exige uma
 * conta autenticada. Optou-se por não criar campeonatos reais para que a
 * bateria de testes possa ser executada repetidamente sem efeitos
 * secundários.</p>
 */
public class UserStory8Test {

    private WebDriver driver;
    private UserStory8 userStory8;

    /** Abre o Chrome e a página de criação de campeonatos antes de cada teste. */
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
        userStory8 = new UserStory8(driver);
        userStory8.openCreateTournament();
    }

    /** Fecha o navegador no fim de cada teste. */
    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /** Valida que o formulário de criação de campeonatos é apresentado. */
    @Test
    @DisplayName("US8 - o formulário de criação de campeonato é apresentado")
    public void testCreateTournamentFormIsShown() {
        assertTrue(userStory8.isFormVisible(),
                "O formulário de criação de campeonato não está visível.");
        assertEquals("Create and share", userStory8.createButtonText(),
                "O botão de criação não tem o texto esperado.");
        assertEquals("Battleship", userStory8.gameName(),
                "O campeonato não está associado ao jogo Battleship.");
    }

    /** Valida que o nome do campeonato pode ser indicado no formulário. */
    @Test
    @DisplayName("US8 - o nome do campeonato pode ser indicado")
    public void testTournamentNameCanBeFilled() {
        userStory8.fillTournamentName(UserStory8.TOURNAMENT_NAME);

        assertEquals(UserStory8.TOURNAMENT_NAME,
                driver.findElement(org.openqa.selenium.By.cssSelector("#tf-name")).getAttribute("value"),
                "O nome introduzido não ficou registado no formulário.");
    }

    /** Valida que a criação do campeonato exige autenticação. */
    @Test
    @DisplayName("US8 - a criação do campeonato exige autenticação")
    public void testCreationRequiresAuthentication() {
        userStory8.fillTournamentName(UserStory8.TOURNAMENT_NAME);
        userStory8.submitTournament();

        assertTrue(userStory8.isLoginRequested(),
                "Era esperado o pedido de autenticação antes de criar o campeonato.");
    }
}
