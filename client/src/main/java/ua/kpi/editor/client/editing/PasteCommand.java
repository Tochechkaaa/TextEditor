package ua.kpi.editor.client.editing;

import javafx.scene.input.Clipboard;

public class PasteCommand extends ReplaceTextCommand {

    public PasteCommand(TextBuffer buffer, int start, int end) {
        super(buffer, start, end, clipboardText());
    }

    public static boolean canPaste() {
        return Clipboard.getSystemClipboard().hasString();
    }

    private static String clipboardText() {
        String text = Clipboard.getSystemClipboard().getString();
        return text == null ? "" : text.replace("\r\n", "\n").replace('\r', '\n');
    }
}
