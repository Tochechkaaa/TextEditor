package ua.kpi.editor.client.editing;

import java.util.Optional;

public class InsertTextCommand implements EditorCommand {
    private final TextBuffer buffer;
    private final int position;
    private final String text;
    private int caretBefore;

    public InsertTextCommand(TextBuffer buffer, int position, String text) {
        this.buffer = buffer;
        this.position = position;
        this.text = text;
    }

    @Override
    public void execute() {
        caretBefore = buffer.caret();
        buffer.insert(position, text);
    }

    @Override
    public void undo() {
        buffer.delete(position, position + text.length());
        buffer.placeCaret(caretBefore);
    }

    @Override
    public Optional<RecordedEdit> describe() {
        return Optional.of(new RecordedEdit(RecordedEdit.Type.INSERT, position, position, text));
    }
}
