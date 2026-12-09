package ua.kpi.editor.server.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import ua.kpi.editor.server.TestDatabase;
import ua.kpi.editor.server.model.Macro;
import ua.kpi.editor.server.model.MacroStep;

@SpringBootTest
class MacroRepositoryTest {

    @Autowired
    private MacroRepository repository;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        TestDatabase.register(registry);
    }

    @Test
    void stepsSurviveJsonRoundTrip() {
        List<MacroStep> steps = List.of(
                new MacroStep("INSERT", 0, 0, "// TODO "),
                new MacroStep("REPLACE", 3, 7, "FIXME"));
        Macro saved = repository.insert(new Macro(null, "todo", steps));

        Macro loaded = repository.findById(saved.id()).orElseThrow();
        assertThat(loaded.name()).isEqualTo("todo");
        assertThat(loaded.steps()).isEqualTo(steps);
    }

    @Test
    void deleteRemovesMacro() {
        Macro saved = repository.insert(new Macro(null, "tmp", List.of(new MacroStep("DELETE", 0, 1, ""))));
        assertThat(repository.delete(saved.id())).isTrue();
        assertThat(repository.findById(saved.id())).isEmpty();
        assertThat(repository.delete(saved.id())).isFalse();
    }
}
