package ua.kpi.editor.client.highlighting;

import java.util.Collection;
import org.fxmisc.richtext.model.StyleSpans;

public interface HighlightingStrategy {

    StyleSpans<Collection<String>> highlight(String text);
}
