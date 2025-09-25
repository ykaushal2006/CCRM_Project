package edu.ccrm.io;

import edu.ccrm.config.AppConfig;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;

/**
 * Backup service that copies exports into timestamped directory and computes recursive size
 */
public class BackupService {
    private final AppConfig cfg = AppConfig.getInstance();

    public Path backupFolder(Path exportFolder) throws IOException {
        String stamp = LocalDateTime.now().format(cfg.getBackupFormatter());
        Path backupRoot = cfg.getDataFolder().resolve("backups");
        Path target = backupRoot.resolve(stamp);
        Files.createDirectories(target);
        // copy recursively
        Files.walk(exportFolder).forEach(src -> {
            try {
                Path rel = exportFolder.relativize(src);
                Path dest = target.resolve(rel);
                if (Files.isDirectory(src)) {
                    Files.createDirectories(dest);
                } else {
                    Files.copy(src, dest, StandardCopyOption.REPLACE_EXISTING);
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
        return target;
    }

    public long computeSizeRecursive(Path folder) throws IOException {
        // recursion with Files.walk
        try (var s = Files.walk(folder)) {
            return s.filter(Files::isRegularFile)
                    .mapToLong(p -> {
                        try {
                            return Files.size(p);
                        } catch (IOException e) {
                            return 0L;
                        }
                    }).sum();
        }
    }
}
