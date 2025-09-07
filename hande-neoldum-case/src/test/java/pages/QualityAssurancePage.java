package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class QualityAssurancePage extends BasePage {
    private final String URL = "https://useinsider.com/careers/quality-assurance/";
    private final By seeAllQAJobsBtn = By
            .xpath("//a[@href='https://useinsider.com/careers/open-positions/?department=qualityassurance']");

    public QualityAssurancePage(WebDriver driver) {
        super(driver);
    }

    public QualityAssurancePage open() {
        driver.get(URL);
        acceptCookiesIfPresent();
        return this;
    }

    public JobsListPage clickSeeAllQAJobs() {
        click(seeAllQAJobsBtn);
        return new JobsListPage(driver);
    }
}
