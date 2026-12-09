package ua.kpi.editor.server.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import ua.kpi.editor.server.TestDatabase;

@SpringBootTest
@AutoConfigureMockMvc
class SettingsControllerTest {

    @Autowired
    private MockMvc mvc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        TestDatabase.register(registry);
    }

    @Test
    void defaultsThenSavedValues() throws Exception {
        mvc.perform(get("/api/settings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.theme").value("light"));

        mvc.perform(put("/api/settings").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fontFamily\": \"Consolas\", \"fontSize\": 16, "
                                + "\"theme\": \"dark\", \"tabSize\": 2}"))
                .andExpect(status().isOk());

        mvc.perform(get("/api/settings"))
                .andExpect(jsonPath("$.theme").value("dark"))
                .andExpect(jsonPath("$.fontSize").value(16));
    }

    @Test
    void outOfRangeValuesAreRejected() throws Exception {
        mvc.perform(put("/api/settings").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fontFamily\": \"Consolas\", \"fontSize\": 200, "
                                + "\"theme\": \"pink\", \"tabSize\": 4}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.fontSize").exists())
                .andExpect(jsonPath("$.fields.theme").exists());
    }
}
