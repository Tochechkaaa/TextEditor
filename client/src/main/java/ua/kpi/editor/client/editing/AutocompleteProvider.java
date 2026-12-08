package ua.kpi.editor.client.editing;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

// Збирає підказки з усіх джерел для слова, яке користувач почав вводити
public class AutocompleteProvider {
    private static final int LIMIT = 15;

    private final List<HintSource> sources;

    public AutocompleteProvider(List<HintSource> sources) {
        this.sources = List.copyOf(sources);
    }

    public List<String> suggest(String prefix, String text, String language) {
        if (prefix.isEmpty()) {
            return List.of();
        }
        String lower = prefix.toLowerCase(Locale.ROOT);
        return sources.stream()
                .flatMap(source -> source.candidates(text, language).stream())
                .filter(word -> word.length() > prefix.length())
                .filter(word -> word.toLowerCase(Locale.ROOT).startsWith(lower))
                .distinct()
                .sorted(Comparator.comparing((String word) -> !word.startsWith(prefix))
                        .thenComparing(String::length)
                        .thenComparing(Comparator.naturalOrder()))
                .limit(LIMIT)
                .toList();
    }

    public static String wordBefore(String text, int caret) {
        int start = caret;
        while (start > 0 && isWordChar(text.charAt(start - 1))) {
            start--;
        }
        return text.substring(start, caret);
    }

    static boolean isWordChar(char ch) {
        return Character.isLetterOrDigit(ch) || ch == '_';
    }
}
