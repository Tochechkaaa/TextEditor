package ua.kpi.editor.client.highlighting;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Один незмінний об'єкт стилю на кожен CSS-клас замість нового на кожен фрагмент
public final class StyleFlyweightFactory {
    private static final Collection<String> NONE = List.of();
    private static final Map<String, Collection<String>> STYLES = new ConcurrentHashMap<>();

    private StyleFlyweightFactory() {
    }

    public static Collection<String> style(String styleClass) {
        return STYLES.computeIfAbsent(styleClass, name -> List.of(name));
    }

    public static Collection<String> none() {
        return NONE;
    }

    public static int size() {
        return STYLES.size();
    }
}
