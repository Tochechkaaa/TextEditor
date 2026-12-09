package ua.kpi.editor.client.editing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class EditingEdgeCasesTest {
    private final StringTextBuffer buffer = new StringTextBuffer("");
    private final CommandHistory history = new CommandHistory();

    @Test
    void historyKeepsOnlyLastFiveHundredSteps() {
        for (int i = 0; i < 501; i++) {
            history.execute(new InsertTextCommand(buffer, 0, "x"));
        }
        for (int i = 0; i < 501; i++) {
            history.undo();
        }
        assertEquals("x", buffer.toString());
        assertFalse(history.canUndo());
    }

    @Test
    void emptyHistoryAndClear() {
        history.undo();
        history.redo();
        history.execute(new InsertTextCommand(buffer, 0, "a"));
        history.undo();
        assertTrue(history.canRedo());
        history.clear();
        assertFalse(history.canUndo());
        assertFalse(history.canRedo());
    }

    @Test
    void deleteDescribesItself() {
        StringTextBuffer text = new StringTextBuffer("abc");
        assertEquals(new RecordedEdit(RecordedEdit.Type.DELETE, 0, 2, ""),
                new DeleteTextCommand(text, 0, 2).describe().orElseThrow());
    }

    @Test
    void macroBeforeTextStartDoesNotPlay() {
        StringTextBuffer text = new StringTextBuffer("abc");
        List<RecordedEdit> steps = List.of(new RecordedEdit(RecordedEdit.Type.INSERT, -5, -5, "x"));
        assertFalse(new MacroPlayer(text, history).play(steps, 0));
        assertFalse(new MacroPlayer(text, history).play(List.of(), 0));
        assertEquals("abc", text.toString());
    }

    @Test
    void hintsAreLimitedAndWordsWithUnderscoreCount() {
        AutocompleteProvider provider = new AutocompleteProvider(List.of(new DocumentWordsSource()));
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < 20; i++) {
            text.append(" item_").append(i);
        }
        assertEquals(15, provider.suggest("item", text.toString(), "text").size());
        assertEquals("my_var", AutocompleteProvider.wordBefore("(my_var", 7));
        assertEquals("", AutocompleteProvider.wordBefore("", 0));
    }

    @Test
    void macroWithDeleteStepIsReplayed() {
        StringTextBuffer text = new StringTextBuffer("a1b2");
        List<RecordedEdit> steps = List.of(new RecordedEdit(RecordedEdit.Type.DELETE, 1, 2, ""));
        assertTrue(new MacroPlayer(text, history).play(steps, 0));
        assertTrue(new MacroPlayer(text, history).play(steps, 1));
        assertEquals("ab", text.toString());
    }
}
