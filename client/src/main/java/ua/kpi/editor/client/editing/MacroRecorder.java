package ua.kpi.editor.client.editing;

import java.util.ArrayList;
import java.util.List;

// Позиції зберігаються відносно каретки на момент початку запису
public class MacroRecorder {
    private final List<RecordedEdit> steps = new ArrayList<>();
    private boolean recording;
    private int baseCaret;

    public void start(int caret) {
        steps.clear();
        baseCaret = caret;
        recording = true;
    }

    public void record(EditorCommand command) {
        if (recording) {
            command.describe().ifPresent(edit -> steps.add(edit.shifted(-baseCaret)));
        }
    }

    public List<RecordedEdit> stop() {
        recording = false;
        return List.copyOf(steps);
    }

    public boolean isRecording() {
        return recording;
    }
}
