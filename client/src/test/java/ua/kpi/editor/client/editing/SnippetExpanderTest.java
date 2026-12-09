package ua.kpi.editor.client.editing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

class SnippetExpanderTest {
    private final SnippetExpander expander = new SnippetExpander();
    private final StringTextBuffer buffer = new StringTextBuffer("x = sout");

    SnippetExpanderTest() {
        expander.setSnippets(Map.of("sout", "System.out.println();", "my_var", "value"));
    }

    @Test
    void triggerBeforeCaretIsReplacedAndUndone() {
        EditorCommand command = expander.createExpansion(buffer, buffer.toString(), 8).orElseThrow();
        command.execute();
        assertEquals("x = System.out.println();", buffer.toString());
        command.undo();
        assertEquals("x = sout", buffer.toString());
    }

    @Test
    void underscoreAndDigitsBelongToTrigger() {
        StringTextBuffer text = new StringTextBuffer("(my_var");
        expander.createExpansion(text, text.toString(), 7).orElseThrow().execute();
        assertEquals("(value", text.toString());
    }

    @Test
    void nothingToExpand() {
        assertTrue(expander.createExpansion(buffer, buffer.toString(), 4).isEmpty());
        assertTrue(expander.createExpansion(buffer, buffer.toString(), 7).isEmpty());
        assertTrue(expander.createExpansion(buffer, "", 0).isEmpty());
    }

    @Test
    void snippetsCanBeReplaced() {
        expander.setSnippets(Map.of());
        assertTrue(expander.createExpansion(buffer, buffer.toString(), 8).isEmpty());
    }
}
