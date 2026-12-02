package ua.kpi.editor.client.editing;

public interface EditorCommand {

    void execute();

    void undo();
}
