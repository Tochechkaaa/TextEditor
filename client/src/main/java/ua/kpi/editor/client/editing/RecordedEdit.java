package ua.kpi.editor.client.editing;

// Опис однієї зміни тексту для запису в макрос
public record RecordedEdit(Type type, int start, int end, String text) {

    public enum Type {
        INSERT, DELETE, REPLACE
    }

    public RecordedEdit shifted(int delta) {
        return new RecordedEdit(type, start + delta, end + delta, text);
    }
}
