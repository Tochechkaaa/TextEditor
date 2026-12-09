package ua.kpi.editor.client.remote;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ua.kpi.editor.client.editing.RecordedEdit;

class RemoteServicesTest {
    private static final String SNIPPETS = "[{\"id\":1,\"trigger\":\"sout\",\"body\":\"print\",\"language\":\"java\"}]";

    @TempDir
    Path dir;

    private final FakeService service = new FakeService();
    private final ServiceClient online = new ServiceClient(service.url());
    private final ServiceClient offline = new ServiceClient("http://127.0.0.1:1");

    RemoteServicesTest() throws IOException {
    }

    @AfterEach
    void stop() {
        service.close();
    }

    @Test
    void snippetsComeFromCacheWhenServiceIsDown() {
        service.respond("GET /api/snippets", 200, SNIPPETS);
        LocalCache cache = new LocalCache(dir);
        SnippetService snippets = new SnippetService(online, cache);
        assertEquals("sout", snippets.findAll().get(0).trigger());
        assertFalse(snippets.isOffline());

        SnippetService withoutService = new SnippetService(offline, cache);
        assertEquals("print", withoutService.findAll().get(0).body());
        assertTrue(withoutService.isOffline());
        assertTrue(new SnippetService(offline, new LocalCache(dir.resolve("empty"))).findAll().isEmpty());
    }

    @Test
    void snippetCrud() throws ServiceException {
        String json = "{\"id\":1,\"trigger\":\"sout\",\"body\":\"print\",\"language\":\"java\"}";
        service.respond("POST /api/snippets", 201, json)
                .respond("PUT /api/snippets/1", 200, json)
                .respond("DELETE /api/snippets/1", 204, "");
        SnippetService snippets = new SnippetService(online, new LocalCache(dir));
        Snippet created = snippets.create(new Snippet(null, "sout", "print", "java"));
        assertEquals(1L, created.id());
        assertEquals("java", snippets.update(created).language());
        snippets.delete(1);
        assertEquals(3, service.requests().size());
    }

    @Test
    void snippetLanguageMatching() {
        assertTrue(new Snippet(1L, "t", "b", Snippet.ANY_LANGUAGE).appliesTo("python"));
        assertTrue(new Snippet(1L, "t", "b", "Java").appliesTo("java"));
        assertFalse(new Snippet(1L, "t", "b", "java").appliesTo("python"));
    }

    @Test
    void macroIsSavedAsStepsAndRestored() throws ServiceException {
        service.respond("POST /api/macros", 201,
                        "{\"id\":5,\"name\":\"c\",\"steps\":"
                                + "[{\"type\":\"INSERT\",\"start\":0,\"end\":0,\"text\":\"// \"}]}")
                .respond("GET /api/macros", 200,
                        "[{\"id\":5,\"name\":\"c\",\"steps\":[{\"type\":\"DELETE\",\"start\":0,\"end\":3}]}]")
                .respond("DELETE /api/macros/5", 204, "");
        MacroService macros = new MacroService(online, new LocalCache(dir));

        Macro saved = macros.save("c", List.of(new RecordedEdit(RecordedEdit.Type.INSERT, 0, 0, "// ")));
        assertEquals(List.of(new RecordedEdit(RecordedEdit.Type.INSERT, 0, 0, "// ")), MacroService.toEdits(saved));
        assertTrue(service.requests().get(0).contains("\"type\":\"INSERT\""));

        Macro loaded = macros.findAll().get(0);
        assertEquals(List.of(new RecordedEdit(RecordedEdit.Type.DELETE, 0, 3, "")), MacroService.toEdits(loaded));
        assertEquals(1, new MacroService(offline, new LocalCache(dir)).findAll().size());
        macros.delete(5);
    }

    @Test
    void settingsFallBackToCacheThenDefaults() throws ServiceException {
        service.respond("GET /api/settings", 200,
                        "{\"fontFamily\":\"Arial\",\"fontSize\":18,\"theme\":\"dark\",\"tabSize\":2}")
                .respond("PUT /api/settings", 200,
                        "{\"fontFamily\":\"Arial\",\"fontSize\":20,\"theme\":\"light\",\"tabSize\":2}");
        LocalCache cache = new LocalCache(dir);
        EditorSettings loaded = new SettingsService(online, cache).load();
        assertTrue(loaded.isDark());

        assertEquals(loaded, new SettingsService(offline, cache).load());
        assertEquals(EditorSettings.DEFAULT, new SettingsService(offline, new LocalCache(dir.resolve("x"))).load());

        EditorSettings changed = new EditorSettings("Arial", 20, "light", 2);
        new SettingsService(online, cache).save(changed);
        assertEquals(changed, new SettingsService(offline, cache).load());
    }

    @Test
    void damagedCacheIsIgnored() throws IOException {
        Files.writeString(dir.resolve("snippets.json"), "{broken");
        assertTrue(new SnippetService(offline, new LocalCache(dir)).findAll().isEmpty());

        assertTrue(new LocalCache().load("missing-cache-name", null).isEmpty());

        Path file = Files.writeString(dir.resolve("file"), "x");
        new LocalCache(file).save("snippets", List.of());
        assertTrue(new LocalCache(file).load("snippets", null).isEmpty());
    }
}
