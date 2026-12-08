package ua.kpi.editor.client.editing;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public class CommandHistory {
    private static final int LIMIT = 500;

    private final Deque<EditorCommand> undoStack = new ArrayDeque<>();
    private final Deque<EditorCommand> redoStack = new ArrayDeque<>();
    private final List<Consumer<EditorCommand>> listeners = new CopyOnWriteArrayList<>();

    public void execute(EditorCommand command) {
        command.execute();
        undoStack.push(command);
        if (undoStack.size() > LIMIT) {
            undoStack.removeLast();
        }
        redoStack.clear();
        listeners.forEach(listener -> listener.accept(command));
    }

    public void addListener(Consumer<EditorCommand> listener) {
        listeners.add(listener);
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    public void undo() {
        if (canUndo()) {
            EditorCommand command = undoStack.pop();
            command.undo();
            redoStack.push(command);
        }
    }

    public void redo() {
        if (canRedo()) {
            EditorCommand command = redoStack.pop();
            command.execute();
            undoStack.push(command);
        }
    }

    public void clear() {
        undoStack.clear();
        redoStack.clear();
    }
}
