package ua.kpi.editor.client.editing;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

// Розгортає слово перед кареткою в текст сніппета (Tab)
public class SnippetExpander {
    private final Map<String, String> bodies = new HashMap<>();

    public void setSnippets(Map<String, String> triggerToBody) {
        bodies.clear();
        bodies.putAll(triggerToBody);
    }

    public Optional<EditorCommand> createExpansion(TextBuffer buffer, String text, int caret) {
        int start = caret;
        while (start > 0 && isWordChar(text.charAt(start - 1))) {
            start--;
        }
        if (start == caret) {
            return Optional.empty();
        }
        String body = bodies.get(text.substring(start, caret));
        if (body == null) {
            return Optional.empty();
        }
        return Optional.of(new ReplaceTextCommand(buffer, start, caret, body));
    }

    private static boolean isWordChar(char ch) {
        return Character.isLetterOrDigit(ch) || ch == '_';
    }
}
