package ua.kpi.editor.client.fileio;

// Текст із нормалізованими кінцями рядків (\n) і параметрами, з якими його треба зберегти
public record TextFile(String text, TextEncoding encoding, String lineSeparator) {
}
