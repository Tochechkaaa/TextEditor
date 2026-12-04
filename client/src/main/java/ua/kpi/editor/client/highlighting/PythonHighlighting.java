package ua.kpi.editor.client.highlighting;

import java.util.LinkedHashMap;

public class PythonHighlighting extends RegexHighlightingStrategy {

    public PythonHighlighting() {
        super(rules());
    }

    private static LinkedHashMap<String, String> rules() {
        LinkedHashMap<String, String> rules = new LinkedHashMap<>();
        rules.put("comment", "#[^\\n]*");
        rules.put("string", "\"\"\"(?s:.*?)\"\"\"|'''(?s:.*?)'''"
                + "|\"([^\"\\\\\\n]|\\\\.)*\"|'([^'\\\\\\n]|\\\\.)*'");
        rules.put("annotation", "@\\w+");
        rules.put("keyword", words(
                "False", "None", "True", "and", "as", "assert", "async", "await", "break", "class", "continue",
                "def", "del", "elif", "else", "except", "finally", "for", "from", "global", "if", "import",
                "in", "is", "lambda", "nonlocal", "not", "or", "pass", "raise", "return", "try", "while",
                "with", "yield", "self"));
        rules.put("number", "\\b\\d+(\\.\\d+)?\\b");
        return rules;
    }
}
