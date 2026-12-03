package com.nassimokba.webdriver;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class WebdriverManager {

    private final WebdriverConfig config;
    @Autowired
    private WebdriverFactory webdriverFactory;
    private RobustWebdriver webdriver;

    public WebdriverManager(WebdriverConfig config) {
        this.config = config;
    }

    public RobustWebdriver getWebdriver() {
        if (webdriver == null) webdriver = webdriverFactory.create(config);
        return webdriver;
    }

    public void openUrl(String url) {
        getWebdriver().get(url);
    }

    public void quitDriver() {
        if (webdriver != null) {
            webdriver.quit();
            webdriver = null;
        }
    }
}