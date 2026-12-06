package ua.kpi.editor.server.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ua.kpi.editor.server.model.Macro;
import ua.kpi.editor.server.model.MacroStep;

// Кроки макросу зберігаються в одній колонці як JSON
@Repository
public class MacroRepository {
    private static final TypeReference<List<MacroStep>> STEPS_TYPE = new TypeReference<>() { };

    private final JdbcTemplate jdbc;
    private final ObjectMapper json;

    public MacroRepository(JdbcTemplate jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    public List<Macro> findAll() {
        return jdbc.query("SELECT * FROM macros ORDER BY name", this::map);
    }

    public Optional<Macro> findById(long id) {
        return jdbc.query("SELECT * FROM macros WHERE id = ?", this::map, id).stream().findFirst();
    }

    public Macro insert(Macro macro) {
        Long id = jdbc.queryForObject("INSERT INTO macros (name, steps) VALUES (?, ?) RETURNING id",
                Long.class, macro.name(), toJson(macro.steps()));
        return new Macro(id, macro.name(), macro.steps());
    }

    public boolean delete(long id) {
        return jdbc.update("DELETE FROM macros WHERE id = ?", id) > 0;
    }

    private Macro map(ResultSet rs, int rowNum) throws SQLException {
        try {
            return new Macro(rs.getLong("id"), rs.getString("name"), json.readValue(rs.getString("steps"), STEPS_TYPE));
        } catch (JsonProcessingException e) {
            throw new SQLException("Пошкоджені кроки макросу " + rs.getLong("id"), e);
        }
    }

    private String toJson(List<MacroStep> steps) {
        try {
            return json.writeValueAsString(steps);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Не вдалося серіалізувати кроки макросу", e);
        }
    }
}
