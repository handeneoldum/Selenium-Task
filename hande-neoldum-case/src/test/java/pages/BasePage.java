package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public abstract class BasePage {
    protected WebDriver driver;
    protected WebDriverWait wait;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(40));
    }

    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected void click(By locator) {
        waitClickable(locator).click();
    }

    protected void type(By locator, String text) {
        WebElement el = waitVisible(locator);
        el.clear();
        el.sendKeys(text);
    }

    protected boolean isPresent(By locator) {
        try {
            driver.findElement(locator);
            return true;
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    public void acceptCookiesIfPresent() {
        By[] candidates = new By[] {
                By.id("onetrust-accept-btn-handler"),
                By.cssSelector("#onetrust-accept-btn-handler, .onetrust-accept-btn-handler"),
                By.cssSelector("button[aria-label='Accept All'], button#wt-cli-accept-all-btn, .wt-cli-accept-all-btn")
        };
        for (By b : candidates) {
            try {
                if (wait.until(ExpectedConditions.presenceOfElementLocated(b)).isDisplayed()) {
                    driver.findElement(b).click();
                    break;
                }
            } catch (Exception ignored) {
            }
        }
    }
}
