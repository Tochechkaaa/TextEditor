package ua.kpi.editor.client.document;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public class Document {
    private Path path;
    private Charset charset = StandardCharsets.UTF_8;

    public Path getPath() {
        return path;
    }

    public void setPath(Path path) {
        this.path = path;
    }

    public Charset getCharset() {
        return charset;
    }

    public void setCharset(Charset charset) {
        this.charset = charset;
    }

    public String getName() {
        return path == null ? "Без назви" : path.getFileName().toString();
    }
}
