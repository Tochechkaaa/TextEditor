package ua.kpi.editor.client.editing;

import java.util.Optional;

public class DeleteTextCommand implements EditorCommand {
    protected final TextBuffer buffer;
    protected final int start;
    protected final int end;
    private String removed;
    private int caretBefore;

    public DeleteTextCommand(TextBuffer buffer, int start, int end) {
        this.buffer = buffer;
        this.start = start;
        this.end = end;
    }

    @Override
    public void execute() {
        caretBefore = buffer.caret();
        removed = buffer.getText(start, end);
        buffer.delete(start, end);
    }

    @Override
    public void undo() {
        buffer.insert(start, removed);
        buffer.placeCaret(caretBefore);
    }

    @Override
    public Optional<RecordedEdit> describe() {
        return Optional.of(new RecordedEdit(RecordedEdit.Type.DELETE, start, end, ""));
    }
}
