package ua.kpi.editor.client.document;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import ua.kpi.editor.client.fileio.TextEncoding;

class DocumentTest {
    private final EditorEventBus events = new EditorEventBus();
    private final List<DocumentEvent> received = new ArrayList<>();
    private final DocumentListener listener = (event, document) -> received.add(event);
    private final Document document = new Document(events);

    DocumentTest() {
        events.subscribe(listener);
    }

    @Test
    void newDocumentHasDefaults() {
        assertNull(document.getPath());
        assertEquals("Без назви", document.getName());
        assertEquals("text", document.getLanguage());
        assertEquals(TextEncoding.DEFAULT, document.getEncoding());
        assertFalse(document.isModified());
        assertEquals(System.lineSeparator(), document.getLineSeparator());
    }

    @Test
    void changesArePublishedOnlyOnce() {
        document.setPath(Path.of("Main.java"));
        document.setPath(Path.of("Main.java"));
        document.setModified(true);
        document.setModified(true);
        document.setEncoding(new TextEncoding(StandardCharsets.UTF_16LE, true));
        document.setEncoding(new TextEncoding(StandardCharsets.UTF_16LE, true));
        document.getBookmarks().toggle(3);

        assertEquals(List.of(DocumentEvent.PATH_CHANGED, DocumentEvent.MODIFIED_CHANGED,
                DocumentEvent.ENCODING_CHANGED, DocumentEvent.BOOKMARKS_CHANGED), received);
        assertTrue(document.isModified());
        assertEquals("Main.java", document.getName());
    }

    @Test
    void languageFollowsExtension() {
        document.setPath(Path.of("dir", "Main.JAVA"));
        assertEquals("java", document.getLanguage());
        document.setPath(Path.of("script.py"));
        assertEquals("python", document.getLanguage());
        document.setPath(Path.of("notes.txt"));
        assertEquals("text", document.getLanguage());
    }

    @Test
    void unsubscribedListenerGetsNothing() {
        events.unsubscribe(listener);
        document.setModified(true);
        assertTrue(received.isEmpty());
    }

    @Test
    void listenerReceivesTheDocumentItself() {
        List<Document> sources = new ArrayList<>();
        events.subscribe((event, source) -> sources.add(source));
        document.setLineSeparator("\r\n");
        document.setModified(true);
        assertSame(document, sources.get(0));
        assertEquals("\r\n", document.getLineSeparator());
    }
}
