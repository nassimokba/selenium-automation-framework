package com.nassimokba.report.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;

@Component
@Getter
public class ReportConfig {

    private String reportType;
    private String reportName;
    @Setter
    private Path reportPath;
    @Setter
    private Path reportArtifactsPath;
    private Path allureConfigPath;
    private Path allureLiveConfigPath;

    public ReportConfig(@Value("${report.type}") String reportType,
                        @Value("${report.name}") String reportName,
                        @Value("${report.output.path}") String reportOutputPath,
                        @Value("${report.artifacts.path}") String reportArtifactsPath,
                        @Value("${report.allure.config}") String allureConfigPath,
                        @Value("${report.allure.config.live}") String allureLiveConfigPath) {
        this.reportType = reportType;
        this.reportName = reportName;
        this.reportPath = Path.of(reportOutputPath);
        this.reportArtifactsPath = Path.of(reportArtifactsPath);
        if (isAllure()) {
            this.allureConfigPath = requireFile("report.allure.config", allureConfigPath);
            this.allureLiveConfigPath = requireFile("report.allure.config.live", allureLiveConfigPath);
        }
    }

    private static Path requireFile(String key, String value) {
        if (value.isBlank()) {
            throw new IllegalStateException(String.format("Missing property: %s", key));
        }
        Path path = Path.of(value);
        if (!Files.isRegularFile(path)) {
            throw new IllegalStateException(String.format("Property %s does not point to a file: %s", key, path.toAbsolutePath()));
        }
        return path;
    }

    public boolean isAllure() {
        return reportType.equalsIgnoreCase("allure");
    }

    public boolean isExtent() {
        return reportType.equalsIgnoreCase("extent");
    }

}

