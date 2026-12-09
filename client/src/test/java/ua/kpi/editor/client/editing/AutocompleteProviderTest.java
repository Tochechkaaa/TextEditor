package ua.kpi.editor.client.editing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class AutocompleteProviderTest {
    private final AutocompleteProvider provider =
            new AutocompleteProvider(List.of(new KeywordSource(), new DocumentWordsSource()));

    @Test
    void suggestsKeywordsForLanguage() {
        List<String> hints = provider.suggest("ret", "", "java");
        assertEquals(List.of("return"), hints);
        assertTrue(provider.suggest("ret", "", "text").isEmpty());
    }

    @Test
    void suggestsWordsFromDocumentWithoutDuplicates() {
        String text = "counter = 1\ncounterMax = counter + 10\nсписок = []";
        List<String> hints = provider.suggest("cou", text, "python");
        assertEquals(List.of("counter", "counterMax"), hints);
        assertEquals(List.of("список"), provider.suggest("сп", text, "python"));
    }

    @Test
    void exactCaseMatchesGoFirst() {
        List<String> hints = provider.suggest("Str", "string strange", "java");
        assertEquals("String", hints.get(0));
    }

    @Test
    void emptyPrefixGivesNothingAndWordItselfIsSkipped() {
        assertTrue(provider.suggest("", "value", "java").isEmpty());
        assertFalse(provider.suggest("val", "value", "java").contains("val"));
    }

    @Test
    void wordBeforeCaret() {
        assertEquals("prin", AutocompleteProvider.wordBefore("x = prin", 8));
        assertEquals("", AutocompleteProvider.wordBefore("a b ", 4));
    }
}
