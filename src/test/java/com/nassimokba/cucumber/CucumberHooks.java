package com.nassimokba.cucumber;

import com.nassimokba.context.GlobalExecutionContext;
import com.nassimokba.report.MimeType;
import com.nassimokba.report.factory.AttachmentFactory;
import com.nassimokba.utils.LoggerUtils;
import com.nassimokba.webdriver.WebdriverManager;
import com.nassimokba.webdriver.bidi.BrowserMonitor;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class CucumberHooks {

    private Logger logger = LoggerUtils.getLogger(CucumberHooks.class);

    @Value("${base.url}")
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

    private void handleFailedScenario(com.nassimokba.report.model.Scenario scenario) {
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
