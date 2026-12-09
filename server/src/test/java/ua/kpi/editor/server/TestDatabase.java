package ua.kpi.editor.server;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.test.context.DynamicPropertyRegistry;

// Окрема тимчасова база SQLite для кожного тестового класу
public final class TestDatabase {

    private TestDatabase() {
    }

    public static void register(DynamicPropertyRegistry registry) {
        try {
            Path file = Files.createTempFile("editor-test", ".db");
            file.toFile().deleteOnExit();
            registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + file.toAbsolutePath());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
