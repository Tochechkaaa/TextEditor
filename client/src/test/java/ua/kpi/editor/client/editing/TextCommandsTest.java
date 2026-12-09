package ua.kpi.editor.client.editing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TextCommandsTest {

    @Test
    void insertAndUndo() {
        StringTextBuffer buffer = new StringTextBuffer("Hello world");
        EditorCommand command = new InsertTextCommand(buffer, 5, ",");

        command.execute();
        assertEquals("Hello, world", buffer.toString());

        command.undo();
        assertEquals("Hello world", buffer.toString());
    }

    @Test
    void deleteRestoresRemovedText() {
        StringTextBuffer buffer = new StringTextBuffer("Hello world");
        EditorCommand command = new DeleteTextCommand(buffer, 5, 11);

        command.execute();
        assertEquals("Hello", buffer.toString());

        command.undo();
        assertEquals("Hello world", buffer.toString());
    }

    @Test
    void replaceAndUndo() {
        StringTextBuffer buffer = new StringTextBuffer("int x = 1;");
        EditorCommand command = new ReplaceTextCommand(buffer, 4, 5, "count");

        command.execute();
        assertEquals("int count = 1;", buffer.toString());

        command.undo();
        assertEquals("int x = 1;", buffer.toString());
    }

    @Test
    void undoRestoresCaretPosition() {
        StringTextBuffer buffer = new StringTextBuffer("abcdef");
        buffer.placeCaret(2);
        EditorCommand command = new DeleteTextCommand(buffer, 2, 4);

        command.execute();
        buffer.placeCaret(0);
        command.undo();

        assertEquals("abcdef", buffer.toString());
        assertEquals(2, buffer.caret());
    }
}
