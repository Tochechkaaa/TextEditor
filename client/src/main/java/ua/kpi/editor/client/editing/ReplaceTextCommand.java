package ua.kpi.editor.client.editing;

import java.util.Optional;

// Заміна виділеного фрагмента новим текстом
public class ReplaceTextCommand implements EditorCommand {
    private final TextBuffer buffer;
    private final int start;
    private final int end;
    private final String text;
    private String removed;
    private int caretBefore;

    public ReplaceTextCommand(TextBuffer buffer, int start, int end, String text) {
        this.buffer = buffer;
        this.start = start;
        this.end = end;
        this.text = text;
    }

    @Override
    public void execute() {
        caretBefore = buffer.caret();
        removed = buffer.getText(start, end);
        buffer.delete(start, end);
        buffer.insert(start, text);
    }

    @Override
    public void undo() {
        buffer.delete(start, start + text.length());
        buffer.insert(start, removed);
        buffer.placeCaret(caretBefore);
    }

    @Override
    public Optional<RecordedEdit> describe() {
        return Optional.of(new RecordedEdit(RecordedEdit.Type.REPLACE, start, end, text));
    }
}
