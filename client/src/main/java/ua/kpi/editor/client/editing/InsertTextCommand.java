package ua.kpi.editor.client.editing;

public class InsertTextCommand implements EditorCommand {
    private final TextBuffer buffer;
    private final int position;
    private final String text;

    public InsertTextCommand(TextBuffer buffer, int position, String text) {
        this.buffer = buffer;
        this.position = position;
        this.text = text;
    }

    @Override
    public void execute() {
        buffer.insert(position, text);
    }

    @Override
    public void undo() {
        buffer.delete(position, position + text.length());
    }
}
