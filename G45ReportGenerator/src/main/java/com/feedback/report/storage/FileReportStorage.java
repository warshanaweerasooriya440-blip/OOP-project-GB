package com.feedback.report.storage;

import com.feedback.report.exception.ReportGenerationException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Saves reports as files in a folder that is set in a configuration file. */
public final class FileReportStorage implements ReportStorage {

    private static final String CONFIG_KEY = "report.storage.path";

    private final Path baseFolder;

    public FileReportStorage(Path baseFolder) {
        if (baseFolder == null) {
            throw new ReportGenerationException("Storage folder is required");
        }
        this.baseFolder = baseFolder;
    }

    /** Reads the folder from a properties file, so it is never typed in the code. */
    public static FileReportStorage fromConfig(Path configFile) {
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(configFile)) {
            props.load(in);
        } catch (IOException e) {
            throw new ReportGenerationException("Cannot read config file: " + configFile);
        }
        String folder = props.getProperty(CONFIG_KEY);
        if (folder == null || folder.isBlank()) {
            throw new ReportGenerationException("Config is missing " + CONFIG_KEY);
        }
        return new FileReportStorage(Path.of(folder.trim()));
    }

    @Override
    public String save(String fileName, byte[] content) {
        if (fileName == null || fileName.isBlank()) {
            throw new ReportGenerationException("File name is required");
        }
        if (fileName.contains("/") || fileName.contains("\\") || fileName.contains("..")) {
            throw new ReportGenerationException("File name must not contain folders");
        }
        if (content == null || content.length == 0) {
            throw new ReportGenerationException("Report content is empty");
        }
        try {
            Files.createDirectories(baseFolder);
            Path target = baseFolder.resolve(fileName);
            Files.write(target, content);
            return target.toString();
        } catch (IOException e) {
            throw new ReportGenerationException("Could not save the report: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        ReportStorage storage = fromConfig(Path.of("report.properties"));
        String saved = storage.save("test.txt",
                "Hello report".getBytes(StandardCharsets.UTF_8));
        System.out.println("Saved to: " + saved);
    }
}