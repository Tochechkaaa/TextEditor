package ua.kpi.editor.client.editing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CommandHistoryTest {
    private final StringTextBuffer buffer = new StringTextBuffer("");
    private final CommandHistory history = new CommandHistory();

    @Test
    void undoAndRedoInOrder() {
        history.execute(new InsertTextCommand(buffer, 0, "a"));
        history.execute(new InsertTextCommand(buffer, 1, "b"));
        assertEquals("ab", buffer.toString());

        history.undo();
        assertEquals("a", buffer.toString());
        history.undo();
        assertEquals("", buffer.toString());
        assertFalse(history.canUndo());

        history.redo();
        history.redo();
        assertEquals("ab", buffer.toString());
        assertFalse(history.canRedo());
    }

    @Test
    void newCommandClearsRedo() {
        history.execute(new InsertTextCommand(buffer, 0, "a"));
        history.undo();
        assertTrue(history.canRedo());

        history.execute(new InsertTextCommand(buffer, 0, "b"));
        assertFalse(history.canRedo());
        assertEquals("b", buffer.toString());
    }

    @Test
    void undoOnEmptyHistoryDoesNothing() {
        history.undo();
        history.redo();
        assertEquals("", buffer.toString());
    }

    @Test
    void historyIsLimited() {
        for (int i = 0; i < 600; i++) {
            history.execute(new InsertTextCommand(buffer, buffer.toString().length(), "x"));
        }
        int undone = 0;
        while (history.canUndo()) {
            history.undo();
            undone++;
        }
        assertEquals(500, undone);
        assertEquals(100, buffer.toString().length());
    }
}
