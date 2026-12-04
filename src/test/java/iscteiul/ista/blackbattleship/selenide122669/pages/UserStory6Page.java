package iscteiul.ista.blackbattleship.selenide122669.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import iscteiul.ista.blackbattleship.CookieBanner;
import org.openqa.selenium.By;
import org.openqa.selenium.support.FindBy;

import java.time.Duration;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.clickable;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.closeWebDriver;
import static com.codeborne.selenide.Selenide.executeJavaScript;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.open;

/**
 * Page Object (Selenide) da User Story 6: posicionamento dos navios.
 *
 * <p>Depois de iniciada a partida contra o robô, o tabuleiro "Your boats"
 * apresenta a frota já colocada (17 células: 5 + 4 + 3 + 3 + 2).</p>
 */
public class UserStory6Page {

    /** Endereço do jogo Battleship. */
    public static final String GAME_URL = "https://papergames.io/en/battleship";

    /** XPath do botão que inicia a partida contra o robô. */
    public static final String ROBOT_BUTTON_XPATH =
            "//button[contains(normalize-space(.), 'Play vs robot')]";

    /** Nickname usado nas partidas automatizadas. */
    public static final String NICKNAME = "Tester122669";

    /** Células da frota: 5 + 4 + 3 + 3 + 2. */
    public static final int FLEET_SIZE = 17;

    /** Aviso de cookies. */
    @FindBy(css = ".fc-cta-do-not-consent")
    public SelenideElement cookieButton;

    /** Botão que inicia a partida contra o robô. */
    @FindBy(xpath = "//button[contains(normalize-space(.), 'Play vs robot')]")
    public SelenideElement playVsRobotButton;

    /** Campo do nickname apresentado no primeiro acesso. */
    @FindBy(css = "mat-dialog-container input")
    public SelenideElement nicknameField;

    /** Botão de confirmação do nickname. */
    @FindBy(xpath = "//mat-dialog-container//button[contains(normalize-space(.), 'Continue')]")
    public SelenideElement continueButton;

    /** Tabuleiros apresentados durante a partida. */
    @FindBy(css = "table.table-board")
    public ElementsCollection boards;

    /** Células ocupadas pela frota do jogador. */
    @FindBy(css = ".ship-cell")
    public ElementsCollection shipCells;

    /** Botões de arma disponíveis. */
    @FindBy(css = ".weapon-button")
    public ElementsCollection weaponButtons;

    /** Abre a página do jogo. */
    public void openGame() {
        open(GAME_URL);
    }

    /** Recusa o aviso de cookies, se estiver presente. */
    public void rejectCookies() {
        if (!cookieButton.exists()) {
            return;
        }
        try {
            cookieButton.shouldBe(clickable, Duration.ofSeconds(10)).click();
        } catch (RuntimeException bannerIrremovivel) {
            executeJavaScript("document.querySelectorAll('.fc-consent-root,.fc-dialog-overlay,.fc-monolist')"
                    + ".forEach(e => e.remove());");
        }
    }

    /** Inicia uma partida contra o robô, indicando o nickname se for pedido. */
    public void startGameAgainstRobot() {
        RuntimeException ultimaFalha = null;
        for (int tentativa = 1; tentativa <= 4; tentativa++) {
            try {
                if (tentativa > 1) {
                    closeWebDriver();
                }
                open(GAME_URL);
                WebDriverRunner.getWebDriver().manage().deleteAllCookies();
                open(GAME_URL);
                CookieBanner.reject(WebDriverRunner.getWebDriver());
                SelenideElement botaoRobot = primeiroVisivel(ROBOT_BUTTON_XPATH);
                clicarPorJavaScript(botaoRobot);
                preencherNickname();
                new org.openqa.selenium.support.ui.WebDriverWait(
                        WebDriverRunner.getWebDriver(), Duration.ofSeconds(20))
                        .until(d -> d.getCurrentUrl().contains("/en/r/"));
                $$("td[class*='cell-']").shouldHave(sizeGreaterThan(100), Duration.ofSeconds(30));
                boards.shouldHave(size(2));
                return;
            } catch (RuntimeException falha) {
                ultimaFalha = falha;
                CookieBanner.remove(WebDriverRunner.getWebDriver());
            }
        }
        throw ultimaFalha;
    }

    /**
     * Clica num elemento através de JavaScript.
     *
     * <p>O clique por JavaScript é usado porque o diálogo do Angular ainda está
     * a animar quando o teste começa, o que provoca
     * {@code ElementNotInteractableException} e
     * {@code ElementClickInterceptedException} nos cliques normais.</p>
     *
     * @param elemento elemento a clicar
     */
    private SelenideElement primeiroVisivel(String xpath) {
        ElementsCollection candidatos = $$(By.xpath(xpath)).filterBy(visible);
        candidatos.shouldHave(
                com.codeborne.selenide.CollectionCondition.sizeGreaterThanOrEqual(1),
                Duration.ofSeconds(20));
        return candidatos.last();
    }

    private void clicarPorJavaScript(SelenideElement elemento) {
        executeJavaScript("arguments[0].click();", elemento);
    }

    /**
     * Preenche o nickname no diálogo inicial, se este for apresentado.
     *
     * <p>O valor é escrito por JavaScript (e o evento {@code input} emitido)
     * para não depender da animação do diálogo.</p>
     */
    private void preencherNickname() {
        try {
            nicknameField.shouldBe(visible, Duration.ofSeconds(10));
            executeJavaScript("arguments[0].value = arguments[1];"
                    + "arguments[0].dispatchEvent(new Event('input', {bubbles: true}));",
                    nicknameField, NICKNAME);
            clicarPorJavaScript(continueButton);
        } catch (RuntimeException semDialogo) {
            // a sessão já tem nickname guardado
        }
    }

    /**
     * @return número de tabuleiros visíveis
     */
    public int countBoards() {
        return boards.size();
    }

    /**
     * @return número de células ocupadas pela frota
     */
    public int countShipCells() {
        return shipCells.size();
    }

    /**
     * @return número de botões de arma
     */
    public int countWeaponButtons() {
        return weaponButtons.size();
    }
}
