package ua.kpi.editor.client.highlighting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.Collection;
import org.fxmisc.richtext.model.StyleSpan;
import org.fxmisc.richtext.model.StyleSpans;
import org.junit.jupiter.api.Test;

class HighlightingStrategyTest {

    @Test
    void spansCoverWholeText() {
        String text = "public class A { int x = 42; } // кінець";
        StyleSpans<Collection<String>> spans = new JavaHighlighting().highlight(text);
        assertEquals(text.length(), spans.length());
    }

    @Test
    void javaTokensGetStyles() {
        String text = "@Override\npublic int run() { return 42; } // comment\nString s = \"hi\";";
        JavaHighlighting java = new JavaHighlighting();
        assertEquals("annotation", styleAt(java, text, "@Override"));
        assertEquals("keyword", styleAt(java, text, "public"));
        assertEquals("number", styleAt(java, text, "42"));
        assertEquals("comment", styleAt(java, text, "// comment"));
        assertEquals("string", styleAt(java, text, "\"hi\""));
        assertEquals("", styleAt(java, text, "run"));
    }

    @Test
    void keywordInsideStringIsNotKeyword() {
        String text = "String s = \"return\";";
        assertEquals("string", styleAt(new JavaHighlighting(), text, "return"));
    }

    @Test
    void pythonTokensGetStyles() {
        String text = "def f(self):\n    # note\n    return \"\"\"doc\"\"\"";
        PythonHighlighting python = new PythonHighlighting();
        assertEquals("keyword", styleAt(python, text, "def"));
        assertEquals("comment", styleAt(python, text, "# note"));
        assertEquals("string", styleAt(python, text, "\"\"\"doc"));
    }

    @Test
    void plainTextHasNoStyles() {
        StyleSpans<Collection<String>> spans = new PlainTextHighlighting().highlight("public class");
        assertEquals(1, spans.getSpanCount());
        assertTrue(spans.getStyleSpan(0).getStyle().isEmpty());
    }

    @Test
    void strategyIsChosenByExtension() {
        assertInstanceOf(JavaHighlighting.class, HighlightingStrategies.forPath(Path.of("Main.java")));
        assertInstanceOf(PythonHighlighting.class, HighlightingStrategies.forPath(Path.of("script.PY")));
        assertInstanceOf(PlainTextHighlighting.class, HighlightingStrategies.forPath(Path.of("notes.txt")));
        assertInstanceOf(PlainTextHighlighting.class, HighlightingStrategies.forPath(null));
    }

    @Test
    void stylesAreSharedFlyweights() {
        assertSame(StyleFlyweightFactory.style("keyword"), StyleFlyweightFactory.style("keyword"));
        StyleSpans<Collection<String>> spans = new JavaHighlighting().highlight("int a; int b; int c;");
        Collection<String> first = spans.getStyleSpan(0).getStyle();
        for (StyleSpan<Collection<String>> span : spans) {
            if (span.getStyle().contains("keyword")) {
                assertSame(first, span.getStyle());
            }
        }
        int shared = StyleFlyweightFactory.size();
        new JavaHighlighting().highlight("int d; int e;");
        assertEquals(shared, StyleFlyweightFactory.size());
    }

    private static String styleAt(HighlightingStrategy strategy, String text, String token) {
        int target = text.indexOf(token);
        int position = 0;
        for (StyleSpan<Collection<String>> span : strategy.highlight(text)) {
            if (target < position + span.getLength()) {
                return String.join(",", span.getStyle());
            }
            position += span.getLength();
        }
        throw new AssertionError("Токен не знайдено: " + token);
    }
}
