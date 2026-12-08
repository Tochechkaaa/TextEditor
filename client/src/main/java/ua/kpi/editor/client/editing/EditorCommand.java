package ua.kpi.editor.client.editing;

import java.util.Optional;

public interface EditorCommand {

    void execute();

    void undo();

    // Для запису макросів; команди без зміни тексту нічого не повертають
    default Optional<RecordedEdit> describe() {
        return Optional.empty();
    }
}
