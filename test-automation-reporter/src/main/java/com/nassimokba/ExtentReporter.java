package com.nassimokba;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.nassimokba.model.Attachment;
import com.nassimokba.model.Scenario;
import com.nassimokba.model.StepScenario;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.*;

@Slf4j
@Component
public class ExtentReporter implements IReporter {

    private final Map<String, ExtentTest> features = new HashMap<>();
    private ExtentReports extent;
    private ReportConfig reportConfig;

    private static String addCustomCss() {
        return """
                textarea {
                    field-sizing: content;
                    width: 100%;
                    resize: none;
                }
                """;
    }

    @Override
    public void createReport(ReportConfig reportConfig) {
        this.reportConfig = reportConfig;
        String path = Path.of(reportConfig.getReportPath().toString(), String.format("%s.html", reportConfig.getReportName())).toString();
        ExtentSparkReporter extentSparkReporter = new ExtentSparkReporter(path);
        extentSparkReporter.config().setDocumentTitle(reportConfig.getReportName());
        extentSparkReporter.config().setReportName(reportConfig.getReportName());
        extentSparkReporter.config().setCss(addCustomCss());

        extent = new ExtentReports();
        extent.attachReporter(extentSparkReporter);
        addEnvironmentInfo(reportConfig.getEnvironmentInfo());
    }

    @Override
    public void createScenario(Scenario scenario) {
        ExtentTest node = getOrCreateFeature(scenario.getParentFeature().getName()).createNode(scenario.getName());
        node.getModel().setStartTime(Date.from(scenario.getStartTime()));
        for (StepScenario stepScenario : scenario.getStepList())
            node.log(Status.PASS, stepScenario.getKeyword() + stepScenario.getText());
        if (toExtentStatus(scenario.getStatus()).equals(Status.FAIL)) {
            List<Attachment> attachmentList = scenario.getAttachmentByType(MimeType.IMAGE_PNG);
            for (Attachment attachment : attachmentList) {
                String base64 = Base64.getEncoder().encodeToString(attachment.getContent());
                node.fail(String.format("%s %s",
                        MarkupHelper.createCodeBlock(scenario.getErrorMessage()).getMarkup(),
                        formatScreenshot(base64)));
            }

            attachmentList = scenario.getAttachmentByType(MimeType.TEXT_PLAIN);
            node.info(createAttachmentBlock(attachmentList));
        }
        log.info("createScenario {}", scenario.getId());
    }

    @Override
    public Path getReportArtifactsPath() {
        return reportConfig.getReportArtifactsPath();
    }

    @Override
    public void writeReport() {
        extent.flush();
    }

    @Override
    public void generateReport() {
    }

    @Override
    public boolean isReportCreated() {
        return extent != null;
    }

    @Override
    public void addEnvironmentInfo(Map<String, String> environmentInfo) {
        for (Map.Entry<String, String> info : environmentInfo.entrySet()) {
            if (isUrl(info.getValue())) extent.setSystemInfo(toBold(info.getKey()), toLink(info.getValue()));
            else extent.setSystemInfo(toBold(info.getKey()), info.getValue());
        }
    }

    private ExtentTest getOrCreateFeature(String featureName) {
        ExtentTest feature = features.get(featureName);
        if (feature == null) {
            feature = extent.createTest(featureName);
            features.put(featureName, feature);
        }
        return feature;
    }

    private Status toExtentStatus(String status) {
        switch (status.toUpperCase()) {
            case "PASSED":
                return Status.PASS;
            case "FAILED":
                return Status.FAIL;
            case "SKIPPED":
                return Status.SKIP;
            default:
                return Status.WARNING;
        }
    }

    private String formatScreenshot(String base64) {
        return "<br/><img src='data:image/png;base64," + base64 + "' style='max-width:600px'/>";
    }

    private String createAttachmentBlock(List<Attachment> attachmentList) {
        StringBuilder html = new StringBuilder();
        html.append("<p>Error log files:</p>");
        html.append("<ol>");

        for (Attachment attachment : attachmentList) {
            String url = attachment.getPath().toAbsolutePath().toUri().toString();

            html.append("<li><a href=\"")
                    .append(url)
                    .append("\" target=\"_blank\">")
                    .append(attachment.getName())
                    .append("</a></li>");
        }
        html.append("</ol>");

        return html.toString();
    }

    private boolean isUrl(String value) {
        return value != null && (value.startsWith("http://") || value.startsWith("https://"));
    }

    private String toLink(String url) {
        return String.format("<a href=\"%s\" target=\"_blank\" rel=\"noopener\">%s</a>", url, url);
    }

    private String toBold(String text) {
        return String.format("<b>%s</b>", text);
    }
}
