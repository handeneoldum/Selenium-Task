package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CareersPage extends BasePage {
    private final By locationsBlock = By.xpath("//*[@id='career-our-location']");
    private final By teamsCustomerSuccess = By.xpath("//h3[normalize-space(text())='Customer Success']");
    private final By teamsSales = By.xpath("//h3[normalize-space(text())='Sales']");
    private final By teamsProductandEngineering = By.xpath("//h3[normalize-space(text())='Product & Engineering']");

    private final By lifeAtInsiderBlock = By.xpath("//h2[normalize-space(text())='Life at Insider']");

    public CareersPage(WebDriver driver) {
        super(driver);
    }

    public boolean sectionsAreVisible() {
        return waitVisible(locationsBlock).isDisplayed()
                && waitVisible(teamsCustomerSuccess).isDisplayed()
                && waitVisible(teamsSales).isDisplayed()
                && waitVisible(teamsProductandEngineering).isDisplayed()
                && waitVisible(lifeAtInsiderBlock).isDisplayed();
    }
}
