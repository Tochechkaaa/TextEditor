package ua.kpi.editor.client.editing;

import java.util.Collection;

public interface HintSource {

    Collection<String> candidates(String text, String language);
}
