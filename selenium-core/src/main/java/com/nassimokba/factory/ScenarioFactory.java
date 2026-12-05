package com.nassimokba.factory;

import com.nassimokba.model.Feature;
import com.nassimokba.model.Scenario;
import io.cucumber.plugin.event.TestCase;

import java.time.Instant;
import java.util.ArrayList;

public class ScenarioFactory {

    public static Scenario buildScenario(TestCase testCase, Feature feature) {
        int index = testCase.getTags().size() - 1;
        String tag = testCase.getTags().get(index).replace("@", "");
        return Scenario.builder()
                .uri(testCase.getUri())
                .parentFeature(feature)
                .line(testCase.getLocation().getLine())
                .id(tag)
                .startTime(Instant.now())
                .description(testCase.getName())
                .consoleError(new ArrayList<>())
                .networkError(new ArrayList<>())
                .stepList(new ArrayList<>())
                .attachments(new ArrayList<>())
                .build();
    }
}
