package ua.kpi.editor.server.repository;

import java.util.concurrent.atomic.AtomicReference;
import org.springframework.stereotype.Repository;
import ua.kpi.editor.server.model.EditorSettings;

@Repository
public class SettingsRepository {
    private final AtomicReference<EditorSettings> settings = new AtomicReference<>(EditorSettings.DEFAULT);

    public EditorSettings load() {
        return settings.get();
    }

    public void save(EditorSettings newSettings) {
        settings.set(newSettings);
    }
}
