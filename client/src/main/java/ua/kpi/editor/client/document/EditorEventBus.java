package ua.kpi.editor.client.document;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class EditorEventBus {
    private final List<DocumentListener> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(DocumentListener listener) {
        listeners.add(listener);
    }

    public void unsubscribe(DocumentListener listener) {
        listeners.remove(listener);
    }

    public void publish(DocumentEvent event, Document document) {
        for (DocumentListener listener : listeners) {
            listener.onDocumentEvent(event, document);
        }
    }
}
