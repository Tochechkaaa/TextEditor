package ua.kpi.editor.server.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ua.kpi.editor.server.model.EditorSettings;

// Налаштування — один рядок з id = 1
@Repository
public class SettingsRepository {
    private final JdbcTemplate jdbc;

    public SettingsRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public EditorSettings load() {
        return jdbc.query("SELECT * FROM settings WHERE id = 1", (rs, rowNum) -> new EditorSettings(
                        rs.getString("font_family"), rs.getInt("font_size"),
                        rs.getString("theme"), rs.getInt("tab_size")))
                .stream().findFirst().orElse(EditorSettings.DEFAULT);
    }

    public void save(EditorSettings settings) {
        jdbc.update("""
                INSERT INTO settings (id, font_family, font_size, theme, tab_size) VALUES (1, ?, ?, ?, ?)
                ON CONFLICT (id) DO UPDATE SET font_family = excluded.font_family, font_size = excluded.font_size,
                    theme = excluded.theme, tab_size = excluded.tab_size
                """, settings.fontFamily(), settings.fontSize(), settings.theme(), settings.tabSize());
    }
}
