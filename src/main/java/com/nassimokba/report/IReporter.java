package com.nassimokba.report;

import com.nassimokba.report.model.ReportConfig;
import com.nassimokba.report.model.Scenario;

import java.nio.file.Path;

public interface IReporter {

    void createReport(ReportConfig reportConfig);

    void createScenario(Scenario scenario);

    boolean isReportCreated();

    Path getReportArtifactsPath();

    void writeReport();

    void generateReport();
}
