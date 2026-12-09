package ua.kpi.editor.client.editing;

// Те, що команди можуть робити з текстом редактора
public interface TextBuffer {

    void insert(int position, String text);

    void delete(int start, int end);

    String getText(int start, int end);

    int textLength();

    int caret();

    void placeCaret(int position);
}
