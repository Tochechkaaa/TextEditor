package ua.kpi.editor.client.document;

import java.nio.file.Path;
import ua.kpi.editor.client.fileio.TextEncoding;

public class Document {
    private Path path;
    private TextEncoding encoding = TextEncoding.DEFAULT;
    private String lineSeparator = System.lineSeparator();
    private boolean modified;

    public Path getPath() {
        return path;
    }

    public void setPath(Path path) {
        this.path = path;
    }

    public TextEncoding getEncoding() {
        return encoding;
    }

    public void setEncoding(TextEncoding encoding) {
        this.encoding = encoding;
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
        this.modified = modified;
    }

    public String getName() {
        return path == null ? "Без назви" : path.getFileName().toString();
    }
}
