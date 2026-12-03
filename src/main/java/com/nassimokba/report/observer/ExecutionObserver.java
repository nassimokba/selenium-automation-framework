package com.nassimokba.report.observer;

import com.nassimokba.report.model.ReportConfig;
import com.nassimokba.report.model.Scenario;

public interface ExecutionObserver {

    void onExecutionStarted(ReportConfig reportConfig);

    void onScenarioStarted(Scenario scenario);

    void onScenarioFinished(Scenario scenario);

    void onExecutionFinished(ReportConfig reportConfig);
}
