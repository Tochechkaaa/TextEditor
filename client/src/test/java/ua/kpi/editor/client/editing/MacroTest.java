package ua.kpi.editor.client.editing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;
import org.junit.jupiter.api.Test;

class MacroTest {
    private final StringTextBuffer buffer = new StringTextBuffer("one\ntwo\n");
    private final CommandHistory history = new CommandHistory();
    private final MacroRecorder recorder = new MacroRecorder();

    MacroTest() {
        history.addListener(recorder::record);
    }

    @Test
    void recordedStepsAreRelativeToStartCaret() {
        recorder.start(4);
        history.execute(new InsertTextCommand(buffer, 4, "// "));
        List<RecordedEdit> steps = recorder.stop();

        assertEquals(List.of(new RecordedEdit(RecordedEdit.Type.INSERT, 0, 0, "// ")), steps);
        assertFalse(recorder.isRecording());
    }

    @Test
    void replayAtAnotherPositionAndUndoAsOneStep() {
        recorder.start(0);
        history.execute(new InsertTextCommand(buffer, 0, "- "));
        history.execute(new ReplaceTextCommand(buffer, 2, 5, "ONE"));
        List<RecordedEdit> steps = recorder.stop();
        assertEquals("- ONE\ntwo\n", buffer.toString());

        new MacroPlayer(buffer, history).play(steps, 6);
        assertEquals("- ONE\n- ONE\n", buffer.toString());

        history.undo();
        assertEquals("- ONE\ntwo\n", buffer.toString());
    }

    @Test
    void commandsOutsideRecordingAreIgnored() {
        history.execute(new InsertTextCommand(buffer, 0, "x"));
        recorder.start(0);
        assertEquals(List.of(), recorder.stop());
    }

    @Test
    void macroThatDoesNotFitIsNotPlayed() {
        List<RecordedEdit> steps = List.of(new RecordedEdit(RecordedEdit.Type.DELETE, 0, 50, ""));
        assertFalse(new MacroPlayer(buffer, history).play(steps, 0));
        assertEquals("one\ntwo\n", buffer.toString());
    }
}
