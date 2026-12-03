package com.nassimokba;

import com.nassimokba.model.ReportConfig;
import com.nassimokba.model.Scenario;

import java.nio.file.Path;

public interface IReporter {

    void createReport(ReportConfig reportConfig);

    void createScenario(Scenario scenario);

    boolean isReportCreated();

    Path getReportArtifactsPath();

    void writeReport();

    void generateReport();
}
