package com.nassimokba.cucumber.plugin;

import com.nassimokba.context.GlobalExecutionContext;
import com.nassimokba.context.SpringContext;
import com.nassimokba.factory.FeatureFactory;
import com.nassimokba.factory.ScenarioFactory;
import com.nassimokba.factory.StepScenarioFactory;
import com.nassimokba.model.Feature;
import com.nassimokba.model.Scenario;
import com.nassimokba.model.StepScenario;
import io.cucumber.plugin.ConcurrentEventListener;
import io.cucumber.plugin.event.*;
import lombok.extern.slf4j.Slf4j;

import java.net.URI;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
public class TestEventListenerPlugin implements ConcurrentEventListener {

    private final Map<URI, Feature> features = new LinkedHashMap<>();
    private GlobalExecutionContext globalExecutionContext;

    @Override
    public void setEventPublisher(EventPublisher eventPublisher) {
        eventPublisher.registerHandlerFor(TestRunStarted.class, this::onTestRunStarted);
        eventPublisher.registerHandlerFor(TestSourceRead.class, this::onTestSourceRead);
        eventPublisher.registerHandlerFor(TestCaseStarted.class, this::onTestCaseStarted);
        eventPublisher.registerHandlerFor(TestStepStarted.class, this::onTestStepStarted);
        eventPublisher.registerHandlerFor(EmbedEvent.class, this::onEmbedEvent);
        eventPublisher.registerHandlerFor(WriteEvent.class, this::onWriteEvent);
        eventPublisher.registerHandlerFor(TestStepFinished.class, this::onTestStepFinished);
        eventPublisher.registerHandlerFor(TestCaseFinished.class, this::onTestCaseFinished);
        eventPublisher.registerHandlerFor(TestRunFinished.class, this::onTestRunFinished);
    }

    private void onWriteEvent(WriteEvent writeEvent) {
        log.debug("onWriteEvent");
    }

    private void onEmbedEvent(EmbedEvent embedEvent) {
    }

    private void onTestRunStarted(TestRunStarted testRunStarted) {

    }

    private void onTestSourceRead(TestSourceRead testSourceRead) {
        Feature feature = FeatureFactory.buildFeature(testSourceRead);
        features.put(testSourceRead.getUri(), feature);
    }

    private void onTestCaseStarted(TestCaseStarted testCaseStarted) {
        globalExecutionContext = SpringContext.getBean(GlobalExecutionContext.class);
        globalExecutionContext.startTestExecution();

        Feature feature = features.get(testCaseStarted.getTestCase().getUri());
        Scenario scenario = ScenarioFactory.buildScenario(testCaseStarted.getTestCase(), feature);
        globalExecutionContext.startFeature(feature);
        globalExecutionContext.startScenario(scenario);

    }

    private void onTestStepStarted(TestStepStarted testStep) {
        Step step = StepScenarioFactory.getStep(testStep.getTestStep());
        if (step != null) {
            StepScenario stepScenario = StepScenarioFactory.buildStep(testStep.getTestStep());
            Scenario currentScenario = getCurrentScenario();
            currentScenario.addStep(stepScenario);
            log.debug("onTestStepStarted - {} {}", stepScenario.getKeyword(), stepScenario.getText());
        }
    }

    private void onTestStepFinished(TestStepFinished testStep) {
        Step step = StepScenarioFactory.getStep(testStep.getTestStep());
        if (step != null) {
            Scenario currentScenario = getCurrentScenario();
            if (currentScenario != null && currentScenario.hasSteps()) {
                currentScenario.getCurrentStep().updateStatus(testStep.getResult().getStatus().name());
                if (testStep.getResult().getStatus().equals(Status.FAILED))
                    currentScenario.getCurrentStep().setErrorMessage(testStep.getResult().getError().getMessage());
                log.debug("onTestStepFinished - {} {} {}",
                        currentScenario.getCurrentStep().getKeyword(),
                        currentScenario.getCurrentStep().getText(),
                        currentScenario.getCurrentStep().getStatus());
            }
        }
    }

    private void onTestCaseFinished(TestCaseFinished testCaseFinished) {
        Scenario currentScenario = getCurrentScenario();
        currentScenario.setEndTime(Instant.now());
        currentScenario.setStatus(testCaseFinished.getResult().getStatus().name());
        if (testCaseFinished.getResult().getStatus().equals(Status.FAILED))
            currentScenario.setErrorMessage(testCaseFinished.getResult().getError().getMessage());
        log.debug("onTestCaseFinished - status {}", getCurrentScenario().getStatus());
        globalExecutionContext.endScenario(currentScenario);
    }

    public void onTestRunFinished(TestRunFinished testRunFinished) {
        log.debug("onTestRunFinished");
        globalExecutionContext.endExecution();
    }

    private Scenario getCurrentScenario() {
        return globalExecutionContext.getCurrentScenario();
    }
}
