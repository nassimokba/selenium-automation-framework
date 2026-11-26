package report.observer;

import report.model.ReportConfig;
import report.model.Scenario;

public interface ExecutionObserver {

    void onExecutionStarted(ReportConfig reportConfig);

    void onScenarioStarted(Scenario scenario);

    void onScenarioFinished(Scenario scenario);

    void onExecutionFinished(ReportConfig reportConfig);
}
