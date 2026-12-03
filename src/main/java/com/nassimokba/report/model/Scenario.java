package com.nassimokba.report.model;

import com.nassimokba.report.MimeType;
import com.nassimokba.webdriver.bidi.ConsoleError;
import com.nassimokba.webdriver.bidi.NetworkError;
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
    private ConsoleError consoleError;
    private NetworkError networkError;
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

    public void addConsoleError(ConsoleError consoleError) {
        this.consoleError = consoleError;
    }

    public boolean hasSteps() {
        return !stepList.isEmpty();
    }

    public void addNetworkError(NetworkError networkError) {
        this.networkError = networkError;
    }

    public List<Attachment> getAttachmentByType(MimeType type) {
        return attachments.stream()
                .filter(a -> a.getMimeType().equals(type))
                .collect(Collectors.toList());
    }
}
