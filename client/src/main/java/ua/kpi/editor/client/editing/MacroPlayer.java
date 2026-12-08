package ua.kpi.editor.client.editing;

import java.util.ArrayList;
import java.util.List;

// Відтворює записані зміни від поточної позиції каретки
public class MacroPlayer {
    private final TextBuffer buffer;
    private final CommandHistory history;

    public MacroPlayer(TextBuffer buffer, CommandHistory history) {
        this.buffer = buffer;
        this.history = history;
    }

    public boolean play(List<RecordedEdit> steps, int caret) {
        if (steps.isEmpty() || !fits(steps, caret)) {
            return false;
        }
        List<EditorCommand> commands = new ArrayList<>();
        for (RecordedEdit step : steps) {
            RecordedEdit edit = step.shifted(caret);
            commands.add(switch (edit.type()) {
                case INSERT -> new InsertTextCommand(buffer, edit.start(), edit.text());
                case DELETE -> new DeleteTextCommand(buffer, edit.start(), edit.end());
                case REPLACE -> new ReplaceTextCommand(buffer, edit.start(), edit.end(), edit.text());
            });
        }
        history.execute(new CompositeCommand(commands));
        return true;
    }

    // Грубо перевіряє, що макрос не вийде за межі тексту
    private boolean fits(List<RecordedEdit> steps, int caret) {
        int length = buffer.textLength();
        for (RecordedEdit step : steps) {
            int start = step.start() + caret;
            int end = step.end() + caret;
            if (start < 0 || end > length) {
                return false;
            }
            length += step.text().length() - (end - start);
        }
        return true;
    }
}
