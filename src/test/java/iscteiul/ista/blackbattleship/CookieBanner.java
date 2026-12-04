package iscteiul.ista.blackbattleship;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Utilitário para lidar com o aviso de cookies do site papergames.io.
 *
 * <p>O banner de cookies (OneTrust) sobrepõe-se à página e intercepta cliques,
 * provocando {@link ElementClickInterceptedException}. Esta classe remove o
 * banner quando o botão de recusa não está disponível ou não desaparece.</p>
 */
public final class CookieBanner {

    /** Botão "Reject All" do aviso de cookies. */
    public static final By REJECT_BUTTON = By.cssSelector(".fc-cta-do-not-consent");

    private static final String REMOVER_SCRIPT =
            "document.querySelectorAll('.fc-consent-root,.fc-dialog-overlay,.fc-monolist,"
                    + ".fc-dialog-restricted-content,.fc-footer').forEach(e => e.remove());";

    private CookieBanner() {
    }

    /**
     * Remove do DOM os elementos do aviso de cookies.
     *
     * @param driver instância do WebDriver
     */
    public static void remove(WebDriver driver) {
        ((JavascriptExecutor) driver).executeScript(REMOVER_SCRIPT);
    }

    /**
     * Recusa o aviso de cookies, se estiver presente.
     *
     * @param driver instância do WebDriver
     */
    public static void reject(WebDriver driver) {
        if (driver.findElements(REJECT_BUTTON).isEmpty()) {
            remove(driver);
            return;
        }
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            wait.until(ExpectedConditions.elementToBeClickable(REJECT_BUTTON)).click();
            wait.until(ExpectedConditions.invisibilityOfElementLocated(REJECT_BUTTON));
        } catch (RuntimeException bannerPersistente) {
            remove(driver);
        }
    }

    /**
     * Clica num elemento garantindo que o banner de cookies não intercepta o clique.
     *
     * @param driver  instância do WebDriver
     * @param locator localizador do elemento a clicar
     */
    public static void click(WebDriver driver, By locator) {
        try {
            driver.findElement(locator).click();
        } catch (ElementClickInterceptedException cliqueIntercetado) {
            remove(driver);
            WebElement elemento = driver.findElement(locator);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", elemento);
        }
    }
}
