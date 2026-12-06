package ua.kpi.editor.server.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import ua.kpi.editor.server.model.Snippet;

@Repository
public class SnippetRepository {
    private static final RowMapper<Snippet> MAPPER = (rs, rowNum) -> new Snippet(
            rs.getLong("id"), rs.getString("trigger_word"), rs.getString("body"), rs.getString("language"));

    private final JdbcTemplate jdbc;

    public SnippetRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Snippet> findAll() {
        return jdbc.query("SELECT * FROM snippets ORDER BY trigger_word", MAPPER);
    }

    public Optional<Snippet> findById(long id) {
        return jdbc.query("SELECT * FROM snippets WHERE id = ?", MAPPER, id).stream().findFirst();
    }

    public Snippet insert(Snippet snippet) {
        Long id = jdbc.queryForObject(
                "INSERT INTO snippets (trigger_word, body, language) VALUES (?, ?, ?) RETURNING id",
                Long.class, snippet.trigger(), snippet.body(), snippet.language());
        return new Snippet(id, snippet.trigger(), snippet.body(), snippet.language());
    }

    public boolean update(long id, Snippet snippet) {
        return jdbc.update("UPDATE snippets SET trigger_word = ?, body = ?, language = ? WHERE id = ?",
                snippet.trigger(), snippet.body(), snippet.language(), id) > 0;
    }

    public boolean delete(long id) {
        return jdbc.update("DELETE FROM snippets WHERE id = ?", id) > 0;
    }
}
