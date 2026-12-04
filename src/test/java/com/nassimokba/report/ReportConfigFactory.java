package com.nassimokba.report;

import com.nassimokba.IReporterConfig;
import com.nassimokba.ReportConfig;
import com.nassimokba.utils.DateUtils;
import com.nassimokba.utils.DirectoryUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.file.Path;

@Component
public class ReportConfigFactory implements IReporterConfig {

    @Value("${report.type}")
    private String reportType;
    @Value("${report.name}")
    private String reportName;
    @Value("${report.output.path}")
    private String reportOutputPath;
    @Value("${report.artifacts.path}")
    private String reportArtifactsPath;
    @Value("${report.allure.config}")
    private String allureConfigPath;
    @Value("${report.allure.config.live}")
    private String allureLiveConfigPath;

    @Override
    public ReportConfig load() {
        String timestamp = DateUtils.currentTimestamp(DateUtils.YYYYMMDD_HHMMSS);
        String folder = String.format("%s_%s", timestamp, reportType);

        Path reportPath = DirectoryUtils.createDirectory(Path.of(reportOutputPath).resolve(folder));
        Path artifactsPath = DirectoryUtils.createDirectory(Path.of(reportArtifactsPath).resolve(folder));

        ReportConfig.ReportConfigBuilder reportConfigBuilder = ReportConfig.builder()
                .reportType(reportType)
                .reportName(reportName)
                .reportPath(reportPath)
                .reportArtifactsPath(artifactsPath)
                .allureConfigPath(Path.of(allureConfigPath))
                .allureLiveConfigPath(Path.of(allureLiveConfigPath));

        if ("allure".equalsIgnoreCase(reportType)) {
            reportConfigBuilder.allureConfigPath(Path.of(allureConfigPath))
                    .allureLiveConfigPath(Path.of(allureLiveConfigPath));
        }

        return reportConfigBuilder.build();

    }
}
