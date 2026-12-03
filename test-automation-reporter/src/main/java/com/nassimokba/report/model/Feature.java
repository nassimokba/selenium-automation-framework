package com.nassimokba.report.model;

import lombok.Builder;
import lombok.Getter;

import java.net.URI;
import java.nio.file.Path;
import java.util.List;

@Builder
@Getter
public class Feature {
    private final URI uri;
    private final Path feature;
    private final String id;
    private final String description;
    private final List<Scenario> scenarios;

    public void addScenario(Scenario scenario) {
        scenarios.add(scenario);
    }

    public String getName() {
        return String.format("%s: %s", id, description);
    }
}
