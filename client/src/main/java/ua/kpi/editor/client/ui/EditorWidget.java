package ua.kpi.editor.client.ui;

import org.fxmisc.richtext.CodeArea;
import org.fxmisc.richtext.LineNumberFactory;

public class EditorWidget extends CodeArea {

    public EditorWidget() {
        setParagraphGraphicFactory(LineNumberFactory.get(this));
        getStyleClass().add("editor");
    }
}
