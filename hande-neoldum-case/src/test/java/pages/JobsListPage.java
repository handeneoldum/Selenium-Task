package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class JobsListPage extends BasePage {
    private final By locationDropdown = By.xpath("//*[@id='select2-filter-by-location-container']");
    private final By departmentDropdown = By
            .xpath("//*[@id='select2-filter-by-department-container']");
    private final By select2Option = By.cssSelector(".select2-results__option");
    private final By select2Container = By.cssSelector(".select2-results__options");
    private final By jobCards = By.cssSelector(".position-list-item, .position-list .position-list-item-wrapper");
    private final By positionTitle = By.cssSelector("[data-team] .position-title, .position-title");
    private final By departmentText = By.cssSelector(".position-department");
    private final By locationText = By.cssSelector(".position-location");

    public JobsListPage(WebDriver driver) {
        super(driver);
    }

    private void chooseFromDropdown(By dropdown, String targetText) {
        click(dropdown);

        WebDriverWait longWait = new WebDriverWait(driver, Duration.ofSeconds(20));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        WebElement container = longWait.until(
                ExpectedConditions.visibilityOfElementLocated(select2Container));

        int guard = 0;
        String needle = targetText.toLowerCase();

        while (guard++ < 60) {
            List<WebElement> options = driver.findElements(select2Option);
            for (WebElement opt : options) {
                String txt = opt.getText();
                if (txt != null && !txt.isEmpty() && txt.toLowerCase().contains(needle)) {
                    js.executeScript("arguments[0].scrollIntoView({block:'center'});", opt);
                    longWait.until(ExpectedConditions.elementToBeClickable(opt)).click();
                    return;
                }
            }

            try {
                long scrollTop = ((Number) js.executeScript("return arguments[0].scrollTop;", container)).longValue();
                long clientHeight = ((Number) js.executeScript("return arguments[0].clientHeight;", container))
                        .longValue();
                long scrollHeight = ((Number) js.executeScript("return arguments[0].scrollHeight;", container))
                        .longValue();

                if (scrollTop + clientHeight >= scrollHeight)
                    break;
                js.executeScript(
                        "arguments[0].scrollTop = Math.min(arguments[0].scrollTop + arguments[0].clientHeight, arguments[0].scrollHeight);",
                        container);
                Thread.sleep(150);
            } catch (StaleElementReferenceException sre) {
                container = longWait.until(ExpectedConditions.visibilityOfElementLocated(select2Container));
            } catch (InterruptedException ignored) {
            }
        }

        throw new NoSuchElementException("Dropdown option not found inside select2 container: " + targetText);
    }

    public void filterByLocation(String location) {
        chooseFromDropdown(locationDropdown, location);
    }

    public void filterByDepartment(String department) {

        chooseFromDropdown(departmentDropdown, department);
    }

    public boolean hasAnyJobs() {
        wait.until(ExpectedConditions.or(
                ExpectedConditions.numberOfElementsToBeMoreThan(jobCards, 0),
                ExpectedConditions.presenceOfAllElementsLocatedBy(jobCards)));
        List<WebElement> cards = driver.findElements(jobCards);
        return cards.size() > 0;
    }

    public void assertEachJobMatches(String expDepartment, String expLocation) {

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(40));

        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(jobCards, 0));

        List<WebElement> cards = driver.findElements(jobCards);
        if (cards.isEmpty())
            throw new AssertionError("No jobs found after filtering");
        for (WebElement card : cards) {
            String title = safeText(card, positionTitle);
            String dep = safeText(card, departmentText);
            String loc = safeText(card, locationText);

            if (!title.toLowerCase().contains("quality assurance")) {
                throw new AssertionError("Position title does not contain 'Quality Assurance': " + title);
            }
            if (!dep.toLowerCase().contains(expDepartment.toLowerCase())) {
                throw new AssertionError(
                        "Department mismatch. Expected contains: " + expDepartment + ", Actual: " + dep);
            }
            if (!loc.toLowerCase().contains(expLocation.toLowerCase())) {
                throw new AssertionError("Location mismatch. Expected contains: " + expLocation + ", Actual: " + loc);
            }
        }
    }

    private String safeText(WebElement parent, By childLocator) {
        try {
            return parent.findElement(childLocator).getText().trim();
        } catch (NoSuchElementException e) {
            return "";
        }
    }

    public String clickFirstViewRoleAndGetUrl() {
        new WebDriverWait(driver, Duration.ofSeconds(20))
                .until(ExpectedConditions.numberOfElementsToBeMoreThan(jobCards, 0));

        java.util.List<WebElement> cards = driver.findElements(jobCards);
        if (cards.isEmpty())
            throw new AssertionError("No jobs to open");

        WebElement first = cards.get(0);

        smartScrollTo(first);

        Actions actions = new Actions(driver);
        actions.moveToElement(first).pause(Duration.ofMillis(200)).perform();

        By viewRoleInCard = By.xpath(".//a[contains(., 'View Role') or contains(., 'Apply')]");
        WebDriverWait waitLocal = new WebDriverWait(driver, Duration.ofSeconds(15));

        WebElement btn = waitLocal.until(
                ExpectedConditions.presenceOfNestedElementLocatedBy(first, viewRoleInCard));
        waitLocal.until(ExpectedConditions.visibilityOf(btn));
        waitLocal.until(ExpectedConditions.elementToBeClickable(btn));

        smartScrollTo(btn);
        actions.moveToElement(btn).pause(Duration.ofMillis(100)).perform();

        btn.click();

        for (String w : driver.getWindowHandles()) {
            driver.switchTo().window(w);
        }

        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.urlContains("lever.co"));

        return driver.getCurrentUrl();
    }

    private boolean isInViewport(WebElement el) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        return (Boolean) js.executeScript(
                "var r=arguments[0].getBoundingClientRect();" +
                        "return r.top>=0 && r.left>=0 && r.bottom<=(window.innerHeight||document.documentElement.clientHeight)"
                        +
                        " && r.right<=(window.innerWidth||document.documentElement.clientWidth);",
                el);
    }

    private WebElement scrollableParentOf(WebElement el) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        return (WebElement) js.executeScript(
                "var e=arguments[0];" +
                        "while(e && e!==document.body){" +
                        "  var s=getComputedStyle(e);" +
                        "  if((s.overflowY==='auto'||s.overflowY==='scroll') && e.scrollHeight>e.clientHeight) return e;"
                        +
                        "  e=e.parentElement;" +
                        "}" +
                        "return document.scrollingElement || document.documentElement;",
                el);
    }

    private void smartScrollTo(WebElement el) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        Actions actions = new Actions(driver);

        actions.scrollToElement(el).perform();

        if (!isInViewport(el)) {
            try {
                actions.scrollByAmount(0, 600).perform();
            } catch (Exception ignore) {
            }
        }
        if (isInViewport(el))
            return;
        try {
            js.executeScript("arguments[0].scrollIntoView({block:'center', inline:'nearest'});", el);
            js.executeScript("window.scrollBy(0, -100);");
        } catch (Exception ignore) {
        }
        if (isInViewport(el))
            return;

        WebElement parent = scrollableParentOf(el);
        for (int i = 0; i < 10 && !isInViewport(el); i++) {
            try {
                js.executeScript(
                        "arguments[0].scrollTop = Math.min(arguments[0].scrollTop + arguments[0].clientHeight, arguments[0].scrollHeight);",
                        parent);
                Thread.sleep(120);
            } catch (InterruptedException ignored) {
            }
        }
    }

    public void waitForJobsToRefresh() {
        WebDriverWait w = new WebDriverWait(driver, Duration.ofSeconds(30));

        List<WebElement> before = driver.findElements(jobCards);
        WebElement anchor = before.isEmpty() ? null : before.get(0);

        if (!driver.findElements(By.cssSelector(".select2-container--open")).isEmpty()) {
            driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
        }

        if (anchor != null) {
            try {
                w.until(ExpectedConditions.stalenessOf(anchor));
            } catch (Exception ignored) {
            }
        }

        w.until(ExpectedConditions.numberOfElementsToBeMoreThan(jobCards, 0));

        ((JavascriptExecutor) driver).executeScript("window.scrollBy(0, 500);");
        ((JavascriptExecutor) driver).executeScript("window.scrollBy(0, -250);");
    }

}
