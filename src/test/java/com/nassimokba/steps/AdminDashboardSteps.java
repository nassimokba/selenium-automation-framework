package com.nassimokba.steps;

import io.cucumber.java.en.Then;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AdminDashboardSteps extends BaseStep {

    @Then("I should be redirected to my dashboard")
    public void adminDashboardPage() {
        shadyMeadows.adminDashboardPage().waitForPageToBeLoaded();
    }
}
