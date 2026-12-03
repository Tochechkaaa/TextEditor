package ua.kpi.editor.client.editing;

import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

public class CutCommand extends DeleteTextCommand {

    public CutCommand(TextBuffer buffer, int start, int end) {
        super(buffer, start, end);
    }

    @Override
    public void execute() {
        ClipboardContent content = new ClipboardContent();
        content.putString(buffer.getText(start, end));
        Clipboard.getSystemClipboard().setContent(content);
        super.execute();
    }
}
