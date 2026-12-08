package ua.kpi.editor.client.editing;

import java.util.ArrayList;
import java.util.List;

// Кілька команд як одна: один крок в історії Undo
public class CompositeCommand implements EditorCommand {
    private final List<EditorCommand> commands;

    public CompositeCommand(List<EditorCommand> commands) {
        this.commands = List.copyOf(commands);
    }

    @Override
    public void execute() {
        List<EditorCommand> done = new ArrayList<>();
        try {
            for (EditorCommand command : commands) {
                command.execute();
                done.add(command);
            }
        } catch (RuntimeException e) {
            for (int i = done.size() - 1; i >= 0; i--) {
                done.get(i).undo();
            }
            throw e;
        }
    }

    @Override
    public void undo() {
        for (int i = commands.size() - 1; i >= 0; i--) {
            commands.get(i).undo();
        }
    }
}
