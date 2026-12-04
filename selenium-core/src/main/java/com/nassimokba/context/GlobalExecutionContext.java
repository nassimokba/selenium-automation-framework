package com.nassimokba.context;

import com.nassimokba.model.Feature;
import com.nassimokba.model.Scenario;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class GlobalExecutionContext {

    private List<Feature> featureList = new ArrayList<>();
    @Getter
    private Feature currentFeature;
    @Getter
    private Scenario currentScenario;

    public void startFeature(Feature feature) {
        this.currentFeature = feature;
        addFeature(feature);
    }

    public void startScenario(Scenario scenario) {
        currentScenario = scenario;
        addScenario(scenario);
    }

    public void addFeature(Feature feature) {
        if (!featureList.contains(feature)) featureList.add(feature);
    }

    public void addScenario(Scenario scenario) {
        Feature parentFeature = featureList.stream().filter(feature -> feature.getUri().equals(scenario.getUri())).findFirst().get();
        parentFeature.addScenario(scenario);
    }
}
