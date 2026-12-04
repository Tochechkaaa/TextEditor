package ua.kpi.editor.client.highlighting;

import java.util.LinkedHashMap;

public class JavaHighlighting extends RegexHighlightingStrategy {

    public JavaHighlighting() {
        super(rules());
    }

    private static LinkedHashMap<String, String> rules() {
        LinkedHashMap<String, String> rules = new LinkedHashMap<>();
        rules.put("comment", "//[^\\n]*|/\\*(?s:.*?)\\*/");
        rules.put("string", "\"([^\"\\\\\\n]|\\\\.)*\"|'([^'\\\\\\n]|\\\\.)*'");
        rules.put("annotation", "@\\w+");
        rules.put("keyword", words(
                "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char", "class", "const",
                "continue", "default", "do", "double", "else", "enum", "extends", "final", "finally", "float",
                "for", "goto", "if", "implements", "import", "instanceof", "int", "interface", "long", "native",
                "new", "package", "private", "protected", "public", "return", "short", "static", "strictfp",
                "super", "switch", "synchronized", "this", "throw", "throws", "transient", "try", "void",
                "volatile", "while", "var", "record", "true", "false", "null"));
        rules.put("number", "\\b\\d+(\\.\\d+)?[lLfFdD]?\\b");
        return rules;
    }
}
