package ua.kpi.editor.client.highlighting;

import java.util.Collection;
import org.fxmisc.richtext.model.StyleSpans;
import org.fxmisc.richtext.model.StyleSpansBuilder;

public class PlainTextHighlighting implements HighlightingStrategy {

    @Override
    public StyleSpans<Collection<String>> highlight(String text) {
        return new StyleSpansBuilder<Collection<String>>()
                .add(StyleFlyweightFactory.none(), text.length())
                .create();
    }
}
