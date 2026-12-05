package com.nassimokba;

import com.nassimokba.model.Attachment;
import com.nassimokba.model.Scenario;
import com.nassimokba.model.StepScenario;
import com.nassimokba.utils.DirectoryUtils;
import com.nassimokba.utils.FileUtils;
import com.nassimokba.utils.OSUtils;
import io.qameta.allure.AllureExternalKey;
import io.qameta.allure.AllureLifecycle;
import io.qameta.allure.AttachmentOptions;
import io.qameta.allure.FileSystemResultsWriter;
import io.qameta.allure.model.Status;
import io.qameta.allure.model.StatusDetails;
import io.qameta.allure.model.StepResult;
import io.qameta.allure.model.TestResult;
import io.qameta.allure.util.ResultsUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Component
public class AllureReporter implements IReporter {

    private AllureLifecycle allureReport;
    private AllureExternalKey key;
    private ReportConfig reportConfig;
    private Path reportPath;
    private Path reportArtifactsPath;

    @Override
    public void createReport(ReportConfig reportConfig) {
        this.reportConfig = reportConfig;
        this.reportPath = reportConfig.getReportPath();
        this.reportArtifactsPath = reportConfig.getReportArtifactsPath();
        allureReport = new AllureLifecycle(new FileSystemResultsWriter(reportArtifactsPath));
        key = AllureExternalKey.random(AllureReporter.class);
        addEnvironmentInfo(reportConfig.getEnvironmentInfo());
    }

    @Override
    public void createScenario(Scenario scenario) {
        String uuid = UUID.randomUUID().toString();
        String fullName = String.format("%s: %s", scenario.getParentFeature().getName(), scenario.getName());

        TestResult testResult = new TestResult()
                .setUuid(uuid)
                .setName(scenario.getName())
                .setFullName(fullName)
                .setHistoryId(ResultsUtils.md5(fullName))
                .setLabels(List.of(ResultsUtils.createFeatureLabel(scenario.getParentFeature().getName())));

        allureReport.scheduleTest(key, testResult);
        allureReport.startTest(key);
        allureReport.stopTest(key);

        Status status = toAllureStatus(scenario.getStatus());

        allureReport.updateTest(key, result -> {
            result.setStatus(status);
            result.setStart(scenario.getStartTime().toEpochMilli());
            result.setStop(scenario.getEndTime().toEpochMilli());

            for (StepScenario step : scenario.getStepList()) {
                result.getSteps().add(new StepResult()
                        .setName(step.getText())
                        .setStatus(toAllureStatus(step.getStatus())));
            }
            if (status == Status.FAILED) {
                result.setStatusDetails(new StatusDetails().setMessage(scenario.getErrorMessage()));
                addAttachements(scenario);
            }
        });
    }

    @Override
    public boolean isReportCreated() {
        return allureReport != null;
    }

    @Override
    public Path getReportArtifactsPath() {
        return reportArtifactsPath;
    }

    @Override
    public void writeReport() {
        allureReport.writeTest(key);
        generateHTML(reportConfig.getAllureLiveConfigPath());
    }

    @Override
    public void generateReport() {
        generateHTML(reportConfig.getAllureConfigPath());

        String path = reportPath.toString().replace('\\', '/');
        String openCommand = String.format(".node/node_modules/.bin/allure open \"%s\"", path);
        log.info("To open the report, run this command in your terminal: {}", openCommand);
    }

    @Override
    public void addEnvironmentInfo(Map<String, String> environmentInfo) {
        String content = environmentInfo.entrySet().stream()
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .collect(Collectors.joining(System.lineSeparator()));

        DirectoryUtils.createDirectory(reportArtifactsPath);
        FileUtils.writeContentToFile(reportArtifactsPath.resolve("environment.properties"), content);
    }

    private void addAttachements(Scenario scenario) {
        List<Attachment> attachmentList = scenario.getAttachments();
        for (Attachment attachment : attachmentList) {
            allureReport.addAttachment(key,
                    attachment.getName(),
                    attachment.getMimeType().getValue(),
                    new ByteArrayInputStream(attachment.getContent()),
                    AttachmentOptions.empty());
        }
    }

    private Status toAllureStatus(String status) {
        if (status == null) return Status.BROKEN;

        switch (status.toUpperCase()) {
            case "PASSED":
                return Status.PASSED;
            case "FAILED":
                return Status.FAILED;
            case "SKIPPED":
                return Status.SKIPPED;
            default:
                return Status.BROKEN;
        }
    }

    public void generateHTML(Path config) {
        Path projectRoot = Path.of("").toAbsolutePath();
        List<String> command = buildCommand(projectRoot, config);
        try {
            Process process = new ProcessBuilder(command)
                    .directory(projectRoot.toFile())
                    .inheritIO()
                    .start();
            if (process.waitFor() != 0) {
                log.error("Cannot generate report in {}", reportPath);
            }
        } catch (IOException e) {
            log.warn("Allure 3 CLI not found. Is Node.js installed and `npm install` done?");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private List<String> buildCommand(Path projectRoot, Path config) {
        String binaryName = "allure";
        if (OSUtils.isWindows()) binaryName = "allure.cmd";
        Path allureBin = projectRoot.resolve(".node/node_modules/.bin").resolve(binaryName);

        List<String> command = new ArrayList<>();
        if (OSUtils.isWindows()) {
            command.add("cmd");
            command.add("/c");
        }

        command.addAll(List.of(
                allureBin.toString(), "generate",
                reportArtifactsPath.toString(),
                "--output", reportPath.toString(),
                "--config", projectRoot.resolve(config).toString(),
                "--clean"));
        return command;
    }
}