package ua.kpi.editor.client.document;

import java.nio.file.Path;
import java.util.Locale;
import java.util.Objects;
import ua.kpi.editor.client.fileio.TextEncoding;

public class Document {
    private final EditorEventBus events;
    private final BookmarkManager bookmarks;
    private Path path;
    private TextEncoding encoding = TextEncoding.DEFAULT;
    private String lineSeparator = System.lineSeparator();
    private boolean modified;

    public Document(EditorEventBus events) {
        this.events = events;
        this.bookmarks = new BookmarkManager(() -> events.publish(DocumentEvent.BOOKMARKS_CHANGED, this));
    }

    public Path getPath() {
        return path;
    }

    public void setPath(Path path) {
        if (!Objects.equals(this.path, path)) {
            this.path = path;
            events.publish(DocumentEvent.PATH_CHANGED, this);
        }
    }

    public TextEncoding getEncoding() {
        return encoding;
    }

    public void setEncoding(TextEncoding encoding) {
        if (!this.encoding.equals(encoding)) {
            this.encoding = encoding;
            events.publish(DocumentEvent.ENCODING_CHANGED, this);
        }
    }

    public String getLineSeparator() {
        return lineSeparator;
    }

    public void setLineSeparator(String lineSeparator) {
        this.lineSeparator = lineSeparator;
    }

    public boolean isModified() {
        return modified;
    }

    public void setModified(boolean modified) {
        if (this.modified != modified) {
            this.modified = modified;
            events.publish(DocumentEvent.MODIFIED_CHANGED, this);
        }
    }

    public BookmarkManager getBookmarks() {
        return bookmarks;
    }

    // Мова для сніппетів і підказок: java, python або text
    public String getLanguage() {
        String name = path == null ? "" : path.getFileName().toString().toLowerCase(Locale.ROOT);
        if (name.endsWith(".java")) {
            return "java";
        }
        return name.endsWith(".py") ? "python" : "text";
    }

    public String getName() {
        return path == null ? "Без назви" : path.getFileName().toString();
    }
}
