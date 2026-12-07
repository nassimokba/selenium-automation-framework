package com.nassimokba.cucumber.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/features/login.feature",
        glue = {"com.nassimokba.steps", "com.nassimokba.cucumber"},
        plugin = {"pretty", "com.nassimokba.cucumber.plugin.TestEventListenerPlugin"}
)
public class LoginFeatureRunner extends AbstractTestNGCucumberTests {
}
