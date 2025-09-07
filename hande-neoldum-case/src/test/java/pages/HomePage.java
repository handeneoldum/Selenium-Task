package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {
    private final String URL = "https://useinsider.com/";
    private final By companyMenu = By.xpath("//a[normalize-space(text())='Company']");
    private final By careersLinkInMenu = By.xpath("//a[normalize-space(text())='Careers']");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open() {
        driver.get(URL);

        // class="ins-close-button"
        acceptCookiesIfPresent();
        return this;
    }

    public boolean isOpened() {
        return driver.getTitle().toLowerCase().contains("insider");
    }

    public CareersPage goToCareersViaMenu() {
        click(companyMenu);
        click(careersLinkInMenu);
        return new CareersPage(driver);
    }
}
