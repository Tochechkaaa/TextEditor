package ua.kpi.editor.client.highlighting;

import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;

public final class HighlightingStrategies {
    private static final HighlightingStrategy PLAIN = new PlainTextHighlighting();
    private static final Map<String, HighlightingStrategy> BY_EXTENSION = Map.of(
            "java", new JavaHighlighting(),
            "py", new PythonHighlighting());

    private HighlightingStrategies() {
    }

    public static HighlightingStrategy forPath(Path path) {
        if (path == null) {
            return PLAIN;
        }
        String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
        int dot = name.lastIndexOf('.');
        String extension = dot < 0 ? "" : name.substring(dot + 1);
        return BY_EXTENSION.getOrDefault(extension, PLAIN);
    }
}
