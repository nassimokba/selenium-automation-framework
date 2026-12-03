package com.nassimokba.context;

import com.nassimokba.report.model.Feature;
import com.nassimokba.report.model.ReportConfig;
import com.nassimokba.report.model.Scenario;
import com.nassimokba.report.observer.ReportObserver;
import com.nassimokba.utils.DateUtils;
import com.nassimokba.utils.DirectoryUtils;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Component
public class GlobalExecutionContext {

    @Autowired
    private ReportConfig reportConfig;
    @Autowired
    private ReportObserver reportObserver;
    @Getter
    private List<Feature> featureList = new ArrayList<>();
    @Getter
    private Feature currentFeature;
    @Getter
    private Scenario currentScenario;
    private String executionStartTimestamp;

    public void startTestExecution() {
        if (!isStartTimeSet()) {
            executionStartTimestamp = DateUtils.currentTimestamp(DateUtils.YYYYMMDD_HHMMSS);
            String reportType = String.format("%s_%s", executionStartTimestamp, reportConfig.getReportType());

            Path executionPath = DirectoryUtils.createDirectory(
                    reportConfig.getReportPath().resolve(reportType));

            Path artifactsPath = DirectoryUtils.createDirectory(
                    reportConfig.getReportArtifactsPath().resolve(reportType));

            reportConfig.setReportPath(executionPath);
            reportConfig.setReportArtifactsPath(artifactsPath);
            reportObserver.onExecutionStarted(reportConfig);
        }
    }

    public void startFeature(Feature feature) {
        this.currentFeature = feature;
        addFeature(feature);
    }

    public void startScenario(Scenario scenario) {
        currentScenario = scenario;
        addScenario(scenario);
        reportObserver.onScenarioStarted(scenario);
    }

    public void endScenario(Scenario scenario) {
        reportObserver.onScenarioFinished(scenario);
    }

    public void endExecution() {
        reportObserver.onExecutionFinished(reportConfig);
    }

    public void addFeature(Feature feature) {
        if (!featureList.contains(feature)) featureList.add(feature);
    }

    public void addScenario(Scenario scenario) {
        Feature parentFeature = featureList.stream().filter(feature -> feature.getUri().equals(scenario.getUri())).findFirst().get();
        parentFeature.addScenario(scenario);
    }

    private boolean isStartTimeSet() {
        return executionStartTimestamp != null;
    }
}
