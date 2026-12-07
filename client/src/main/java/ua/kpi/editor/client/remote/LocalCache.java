package ua.kpi.editor.client.remote;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

// Остання отримана від сервісу копія даних у ~/.text-editor
public class LocalCache {
    private final ObjectMapper json = new ObjectMapper();
    private final Path dir;

    public LocalCache() {
        this(Path.of(System.getProperty("user.home"), ".text-editor"));
    }

    public LocalCache(Path dir) {
        this.dir = dir;
    }

    public void save(String name, Object value) {
        try {
            Files.createDirectories(dir);
            json.writeValue(dir.resolve(name + ".json").toFile(), value);
        } catch (IOException e) {
            System.err.println("Не вдалося оновити кеш " + name + ": " + e.getMessage());
        }
    }

    public <T> Optional<T> load(String name, TypeReference<T> type) {
        Path file = dir.resolve(name + ".json");
        if (!Files.exists(file)) {
            return Optional.empty();
        }
        try {
            return Optional.of(json.readValue(file.toFile(), type));
        } catch (IOException e) {
            return Optional.empty();
        }
    }
}
