package ua.kpi.editor.client.remote;

public record EditorSettings(String fontFamily, int fontSize, String theme, int tabSize) {

    public static final EditorSettings DEFAULT = new EditorSettings("Consolas", 14, "light", 4);

    public boolean isDark() {
        return "dark".equals(theme);
    }
}
