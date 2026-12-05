package com.nassimokba;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

@Builder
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
    private Map<String, String> environmentInfo;

    public ReportConfig(String reportType,
                        String reportName,
                        Path reportOutputPath,
                        Path reportArtifactsPath,
                        Path allureConfigPath,
                        Path allureLiveConfigPath,
                        Map<String, String> environmentInfo) {
        this.reportType = reportType;
        this.reportName = reportName;
        this.reportPath = reportOutputPath;
        this.reportArtifactsPath = reportArtifactsPath;
        this.environmentInfo = environmentInfo;
        if (isAllure()) {
            this.allureConfigPath = requireFile("report.allure.config", String.valueOf(allureConfigPath));
            this.allureLiveConfigPath = requireFile("report.allure.config.live", String.valueOf(allureLiveConfigPath));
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

