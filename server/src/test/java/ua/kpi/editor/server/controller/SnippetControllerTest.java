package ua.kpi.editor.server.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
class SnippetControllerTest {

    @Autowired
    private MockMvc mvc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        TestDatabase.register(registry);
    }

    @Test
    void createReadUpdateDelete() throws Exception {
        String body = """
                {"trigger": "main", "body": "public static void main(String[] args) {}", "language": "java"}
                """;
        String created = mvc.perform(post("/api/snippets").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.trigger").value("main"))
                .andReturn().getResponse().getContentAsString();
        long id = Long.parseLong(created.replaceAll(".*\"id\":(\\d+).*", "$1"));

        mvc.perform(get("/api/snippets/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.language").value("java"));

        mvc.perform(put("/api/snippets/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(body.replace("\"main\"", "\"psvm\"")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trigger").value("psvm"));

        mvc.perform(delete("/api/snippets/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/snippets/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void invalidSnippetIsRejected() throws Exception {
        mvc.perform(post("/api/snippets").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trigger\": \"\", \"body\": \"x\", \"language\": \"java\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.trigger").exists());
    }

    @Test
    void duplicateTriggerGivesConflict() throws Exception {
        String body = "{\"trigger\": \"dup\", \"body\": \"x\", \"language\": \"any\"}";
        mvc.perform(post("/api/snippets").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/snippets").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void missingSnippetGivesNotFound() throws Exception {
        String body = "{\"trigger\": \"x\", \"body\": \"y\", \"language\": \"any\"}";
        mvc.perform(put("/api/snippets/9999").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/snippets/9999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/snippets")).andExpect(status().isOk());
    }

    @Test
    void brokenJsonIsBadRequest() throws Exception {
        mvc.perform(post("/api/snippets").contentType(MediaType.APPLICATION_JSON).content("{oops"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Некоректний JSON"));
    }
}
