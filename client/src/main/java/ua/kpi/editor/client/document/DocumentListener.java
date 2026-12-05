package ua.kpi.editor.client.document;

@FunctionalInterface
public interface DocumentListener {

    void onDocumentEvent(DocumentEvent event, Document document);
}
