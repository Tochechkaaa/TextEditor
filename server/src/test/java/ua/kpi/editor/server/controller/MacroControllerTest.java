package ua.kpi.editor.server.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import ua.kpi.editor.server.TestDatabase;

@SpringBootTest
@AutoConfigureMockMvc
class MacroControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        TestDatabase.register(registry);
    }

    @Test
    void createReadListDelete() throws Exception {
        String body = """
                {"name": "comment", "steps": [{"type": "INSERT", "start": 0, "end": 0, "text": "// "}]}
                """;
        String created = mvc.perform(post("/api/macros").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.steps[0].type").value("INSERT"))
                .andReturn().getResponse().getContentAsString();
        long id = Long.parseLong(created.replaceAll(".*\"id\":(\\d+).*", "$1"));

        mvc.perform(get("/api/macros/" + id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("comment"));
        mvc.perform(get("/api/macros")).andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.name == 'comment')]").exists());

        mvc.perform(delete("/api/macros/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/macros/" + id)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Макрос " + id + " не знайдено"));
        mvc.perform(delete("/api/macros/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void macroWithoutStepsOrWithUnknownStepIsRejected() throws Exception {
        mvc.perform(post("/api/macros").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"empty\", \"steps\": []}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.steps").exists());
        mvc.perform(post("/api/macros").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"bad\", \"steps\": [{\"type\": \"JUMP\", \"start\": -1, \"end\": 0}]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields['steps[0].type']").exists());
    }

    @Test
    void damagedStepsInDatabaseGiveServerError() throws Exception {
        jdbc.update("INSERT INTO macros (name, steps) VALUES ('broken', 'not json')");
        mvc.perform(get("/api/macros"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Помилка бази даних"));
        jdbc.update("DELETE FROM macros WHERE name = 'broken'");
    }

    @Test
    void healthIsOk() throws Exception {
        mvc.perform(get("/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("ok"));
    }
}
