package ua.kpi.editor.client.editing;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public class KeywordSource implements HintSource {
    private static final Map<String, List<String>> KEYWORDS = Map.of(
            "java", List.of("abstract", "boolean", "break", "case", "catch", "char", "class", "continue",
                    "default", "double", "else", "enum", "extends", "final", "finally", "float", "for", "if",
                    "implements", "import", "instanceof", "interface", "long", "new", "package", "private",
                    "protected", "public", "record", "return", "static", "String", "super", "switch",
                    "synchronized", "this", "throw", "throws", "try", "var", "void", "while", "System.out.println"),
            "python", List.of("and", "async", "await", "break", "class", "continue", "def", "elif", "else",
                    "except", "finally", "for", "from", "global", "import", "lambda", "None", "nonlocal",
                    "pass", "print", "raise", "return", "self", "True", "False", "try", "while", "with", "yield"));

    @Override
    public Collection<String> candidates(String text, String language) {
        return KEYWORDS.getOrDefault(language, List.of());
    }
}
