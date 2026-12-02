package ua.kpi.editor.client.editing;

public class DeleteTextCommand implements EditorCommand {
    protected final TextBuffer buffer;
    protected final int start;
    protected final int end;
    private String removed;

    public DeleteTextCommand(TextBuffer buffer, int start, int end) {
        this.buffer = buffer;
        this.start = start;
        this.end = end;
    }

    @Override
    public void execute() {
        removed = buffer.getText(start, end);
        buffer.delete(start, end);
    }

    @Override
    public void undo() {
        buffer.insert(start, removed);
    }
}
