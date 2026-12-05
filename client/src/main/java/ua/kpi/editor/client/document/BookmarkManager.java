package ua.kpi.editor.client.document;

import java.util.Collections;
import java.util.NavigableSet;
import java.util.OptionalInt;
import java.util.TreeSet;

// Закладки зберігаються як номери рядків (з 0)
public class BookmarkManager {
    private final TreeSet<Integer> lines = new TreeSet<>();
    private final Runnable onChange;

    public BookmarkManager(Runnable onChange) {
        this.onChange = onChange;
    }

    public void toggle(int line) {
        if (!lines.remove(line)) {
            lines.add(line);
        }
        onChange.run();
    }

    public boolean contains(int line) {
        return lines.contains(line);
    }

    public OptionalInt next(int fromLine) {
        Integer line = lines.higher(fromLine);
        if (line == null && !lines.isEmpty()) {
            line = lines.first();
        }
        return line == null ? OptionalInt.empty() : OptionalInt.of(line);
    }

    public OptionalInt previous(int fromLine) {
        Integer line = lines.lower(fromLine);
        if (line == null && !lines.isEmpty()) {
            line = lines.last();
        }
        return line == null ? OptionalInt.empty() : OptionalInt.of(line);
    }

    // Зсув після вставки (delta > 0) або видалення (delta < 0) рядків після fromLine
    public void shiftLines(int fromLine, int delta) {
        if (delta == 0 || lines.isEmpty() || lines.last() <= fromLine) {
            return;
        }
        TreeSet<Integer> shifted = new TreeSet<>();
        for (int line : lines) {
            if (line <= fromLine) {
                shifted.add(line);
            } else if (delta < 0 && line <= fromLine - delta) {
                shifted.add(fromLine);
            } else {
                shifted.add(line + delta);
            }
        }
        lines.clear();
        lines.addAll(shifted);
        onChange.run();
    }

    public void clear() {
        if (!lines.isEmpty()) {
            lines.clear();
            onChange.run();
        }
    }

    public NavigableSet<Integer> all() {
        return Collections.unmodifiableNavigableSet(lines);
    }
}
