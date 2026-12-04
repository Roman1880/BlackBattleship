package iscteiul.ista.blackbattleship.selenide122669.pages;

import com.codeborne.selenide.SelenideElement;
import org.openqa.selenium.support.FindBy;

import static com.codeborne.selenide.Selenide.$$x;
import static com.codeborne.selenide.Selenide.open;

/**
 * Page Object (Selenide) da User Story 5: guias e instruções do jogo.
 */
public class UserStory5Page {

    /** Endereço da página de guias. */
    public static final String GUIDES_URL = "https://papergames.io/docs/game-guides/";

    /** Cabeçalho principal da página. */
    @FindBy(css = "h1")
    public SelenideElement heading;

    /** Ligação para o guia de Tic-Tac-Toe. */
    @FindBy(css = "a[href='/docs/game-guides/tic-tac-toe/']")
    public SelenideElement ticTacToeGuide;

    /** Ligação para o guia de Connect 4. */
    @FindBy(css = "a[href='/docs/game-guides/connect4/']")
    public SelenideElement connect4Guide;

    /** Ligação para o jogo Battleship no rodapé. */
    @FindBy(css = "footer a[href='https://papergames.io/en/battleship']")
    public SelenideElement battleshipFooterLink;

    /** Abre a página de guias. */
    public void openGuides() {
        open(GUIDES_URL);
    }

    /**
     * @param guideName texto do guia
     * @return {@code true} se o guia estiver publicado
     */
    public boolean hasGuide(String guideName) {
        return !$$x("//a[contains(normalize-space(.), '" + guideName + "')]").isEmpty();
    }

    /**
     * @return {@code true} se o rodapé ligar ao jogo Battleship
     */
    public boolean hasBattleshipLink() {
        return battleshipFooterLink.isDisplayed()
                && "https://papergames.io/en/battleship".equals(
                        battleshipFooterLink.getAttribute("href"));
    }
}
