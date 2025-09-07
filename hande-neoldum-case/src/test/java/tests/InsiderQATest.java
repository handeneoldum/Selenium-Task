package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;

public class InsiderQATest extends BaseTest {

    @Test(description = "End-to-end: Insider QA jobs filtering and Lever redirect")
    public void insiderQATask() {
        // 1) Homepage
        HomePage home = new HomePage(driver).open();
        Assert.assertTrue(home.isOpened(), "Insider homepage did not open");

        // 2) Company Careers
        CareersPage careers = home.goToCareersViaMenu();
        Assert.assertTrue(careers.sectionsAreVisible(), "Careers sections (Locations/Teams/Life) not visible");

        // 3) See all QA jobs
        QualityAssurancePage qaPage = new QualityAssurancePage(driver).open();
        JobsListPage jobs = qaPage.clickSeeAllQAJobs();
        try {
            Thread.sleep(20000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        // Filter: Istanbul, Turkiye + Quality Assurance
        final String LOCATION = "Istanbul, Turkiye";
        final String DEPARTMENT = "Quality Assurance";

        jobs.filterByLocation(LOCATION);
        jobs.filterByDepartment(DEPARTMENT);
        try {
            Thread.sleep(20000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        jobs.waitForJobsToRefresh();

        Assert.assertTrue(jobs.hasAnyJobs(), "No jobs listed after filtering");

        // 4) Validate each job card
        jobs.assertEachJobMatches(DEPARTMENT, LOCATION);

        // 5) View Role
        String url = jobs.clickFirstViewRoleAndGetUrl();
        Assert.assertTrue(url.contains("lever.co"), "Did not redirect to Lever: " + url);
    }
}
