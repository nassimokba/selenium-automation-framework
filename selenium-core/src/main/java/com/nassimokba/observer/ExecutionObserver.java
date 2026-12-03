package com.nassimokba.observer;

import com.nassimokba.model.ReportConfig;
import com.nassimokba.model.Scenario;

public interface ExecutionObserver {

    void onExecutionStarted(ReportConfig reportConfig);

    void onScenarioStarted(Scenario scenario);

    void onScenarioFinished(Scenario scenario);

    void onExecutionFinished(ReportConfig reportConfig);
}
