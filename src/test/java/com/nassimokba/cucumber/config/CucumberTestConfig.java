package com.nassimokba.cucumber.config;

import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.PropertySource;
import org.springframework.test.context.ContextConfiguration;

@CucumberContextConfiguration
@ContextConfiguration(classes = CucumberTestConfig.class)
@ComponentScan(basePackages = {
        "com.nassimokba.webdriver",
        "com.nassimokba.context",
        "com.nassimokba.observer",
        "com.nassimokba.model",
        "com.nassimokba.report",
        "com.nassimokba.pages"})
@PropertySource("classpath:config.properties")
public class CucumberTestConfig {
}