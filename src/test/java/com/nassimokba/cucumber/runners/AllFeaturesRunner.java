package com.nassimokba.cucumber.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"com/nassimokba/steps", "cucumber"},
        plugin = {"pretty", "cucumber.plugin.TestEventListenerPlugin"}
)
public class AllFeaturesRunner extends AbstractTestNGCucumberTests {
}
