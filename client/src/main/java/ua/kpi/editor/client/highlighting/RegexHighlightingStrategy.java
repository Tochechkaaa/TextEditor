package ua.kpi.editor.client.highlighting;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.fxmisc.richtext.model.StyleSpans;
import org.fxmisc.richtext.model.StyleSpansBuilder;

// Спільна логіка для мов: правило = назва CSS-класу + регулярний вираз
public abstract class RegexHighlightingStrategy implements HighlightingStrategy {
    private final Pattern pattern;
    private final List<String> styleClasses;

    protected RegexHighlightingStrategy(LinkedHashMap<String, String> rules) {
        styleClasses = new ArrayList<>(rules.keySet());
        pattern = Pattern.compile(rules.entrySet().stream()
                .map(rule -> "(?<" + rule.getKey() + ">" + rule.getValue() + ")")
                .collect(Collectors.joining("|")));
    }

    protected static String words(String... words) {
        return "\\b(" + String.join("|", words) + ")\\b";
    }

    @Override
    public StyleSpans<Collection<String>> highlight(String text) {
        Matcher matcher = pattern.matcher(text);
        StyleSpansBuilder<Collection<String>> spans = new StyleSpansBuilder<>();
        int last = 0;
        while (matcher.find()) {
            String styleClass = styleClasses.stream()
                    .filter(name -> matcher.group(name) != null)
                    .findFirst()
                    .orElseThrow();
            spans.add(Collections.emptyList(), matcher.start() - last);
            spans.add(Collections.singleton(styleClass), matcher.end() - matcher.start());
            last = matcher.end();
        }
        spans.add(Collections.emptyList(), text.length() - last);
        return spans.create();
    }
}
