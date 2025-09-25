package edu.ccrm.util;

import java.io.IOException;
import java.nio.file.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * demonstrates recursion (using Files.walk is allowed, but we'll show a recursive example)
 */
public final class RecursionUtil {

    public static long directorySizeRecursive(Path dir) throws IOException {
        AtomicLong total = new AtomicLong(0);
        if (!Files.exists(dir)) return 0;
        // use Files.walk for simplicity (but it's recursive internally)
        try (var s = Files.walk(dir)) {
            s.filter(Files::isRegularFile).forEach(p -> {
                try {
                    total.addAndGet(Files.size(p));
                } catch (IOException e) {
                    // ignore
                }
            });
        }
        return total.get();
    }
}
