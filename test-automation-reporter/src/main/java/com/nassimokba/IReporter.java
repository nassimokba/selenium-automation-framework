package com.nassimokba;

import com.nassimokba.model.Scenario;

import java.nio.file.Path;
import java.util.Map;

public interface IReporter {

    void createReport(ReportConfig reportConfig);

    void createScenario(Scenario scenario);

    void addEnvironmentInfo(Map<String, String> environmentInfo);

    boolean isReportCreated();

    Path getReportArtifactsPath();

    void writeReport();

    void generateReport();
}
