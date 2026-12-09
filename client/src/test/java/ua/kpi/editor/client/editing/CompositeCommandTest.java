package ua.kpi.editor.client.editing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class CompositeCommandTest {

    @Test
    void failedStepRollsBackPreviousOnes() {
        StringTextBuffer buffer = new StringTextBuffer("abc");
        CompositeCommand command = new CompositeCommand(List.of(
                new InsertTextCommand(buffer, 0, "1"),
                new DeleteTextCommand(buffer, 2, 99)));

        assertThrows(RuntimeException.class, command::execute);
        assertEquals("abc", buffer.toString());
    }

    @Test
    void plainCommandDescribesNothing() {
        EditorCommand command = new CompositeCommand(List.of());
        command.execute();
        assertTrue(command.describe().isEmpty());
    }
}
