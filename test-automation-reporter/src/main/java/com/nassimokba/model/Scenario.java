package com.nassimokba.model;

import com.nassimokba.MimeType;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.net.URI;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Builder
@Getter
@Setter
public class Scenario {

    private URI uri;
    private int line;
    private Feature parentFeature;
    private Path path;
    private String id;
    private String description;
    private Instant startTime;
    private Instant endTime;
    private List<StepScenario> stepList;
    private StepScenario currentStep;
    private String status;
    private String errorMessage;
    private byte[] screenshot;
    private List<String> consoleError;
    private List<String> networkError;
    private List<Attachment> attachments;

    public void addStep(StepScenario step) {
        stepList.add(step);
        currentStep = step;
    }

    public String getName() {
        return String.format("%s: %s", id, description);
    }

    public StepScenario getCurrentStep() {
        return currentStep;
    }

    public String getDuration() {
        Duration duration = Duration.between(startTime, endTime);

        return String.format("%dm %ds %dms",
                duration.toMinutes(),
                duration.toSecondsPart(),
                duration.toMillisPart());
    }

    public void addAttachment(Attachment attachment) {
        attachments.add(attachment);
    }

    public void addConsoleError(String consoleError) {
        this.consoleError.add(consoleError);
    }

    public boolean hasSteps() {
        return !stepList.isEmpty();
    }

    public void addNetworkError(String networkError) {
        this.networkError.add(networkError);
    }

    public List<Attachment> getAttachmentByType(MimeType type) {
        return attachments.stream()
                .filter(a -> a.getMimeType().equals(type))
                .collect(Collectors.toList());
    }
}
