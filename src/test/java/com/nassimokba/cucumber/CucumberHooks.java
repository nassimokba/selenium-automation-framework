package com.nassimokba.cucumber;

import com.nassimokba.MimeType;
import com.nassimokba.context.GlobalExecutionContext;
import com.nassimokba.factory.AttachmentFactory;
import com.nassimokba.webdriver.WebdriverManager;
import com.nassimokba.webdriver.bidi.BrowserMonitor;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

@Slf4j
public class CucumberHooks {

    @Value("${${environment}.base.url}")
    private String baseUrl;

    @Autowired
    private WebdriverManager webdriverManager;

    @Autowired
    private GlobalExecutionContext globalExecutionContext;

    @Autowired
    private BrowserMonitor browserMonitor;

    @Before
    public void before() {
        browserMonitor.start();
        webdriverManager.openUrl(baseUrl);
    }

    @After
    public void after(Scenario scenario) {
        if (scenario.isFailed()) handleFailedScenario(globalExecutionContext.getCurrentScenario());
        webdriverManager.quitDriver();
        browserMonitor.stop();
    }

    private void handleFailedScenario(com.nassimokba.model.Scenario scenario) {
        try {
            String screenshotPath = scenario.getPath().toString();
            File screenshot = webdriverManager.getWebdriver()
                    .takeScreenshot(screenshotPath,
                            String.format("%s_error", scenario.getId()));

            scenario.addAttachment(AttachmentFactory.buildAttachment(screenshot.toPath(), MimeType.IMAGE_PNG));
            Files.deleteIfExists(screenshot.toPath());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
