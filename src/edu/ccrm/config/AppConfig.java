package edu.ccrm.config;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;

/**
 * Singleton configuration for the application
 */
public final class AppConfig {
    private static AppConfig instance;
    private final Path dataFolder;
    private final DateTimeFormatter backupFormatter;
    private final int maxCreditsPerSemester;

    private AppConfig() {
        // defaults - could be loaded from a file in extended version
        this.dataFolder = Paths.get(System.getProperty("user.home"), "ccrm_data");
        this.backupFormatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
        this.maxCreditsPerSemester = 24;
    }

    public static synchronized AppConfig getInstance() {
        if (instance == null) {
            instance = new AppConfig();
        }
        return instance;
    }

    public Path getDataFolder() {
        return dataFolder;
    }

    public DateTimeFormatter getBackupFormatter() {
        return backupFormatter;
    }

    public int getMaxCreditsPerSemester() {
        return maxCreditsPerSemester;
    }
}
