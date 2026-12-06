package ua.kpi.editor.server.model;

// Один записаний крок: INSERT, DELETE або REPLACE над діапазоном [start, end)
public record MacroStep(String type, int start, int end, String text) {
}
