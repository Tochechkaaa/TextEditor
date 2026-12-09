package ua.kpi.editor.client.document;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.OptionalInt;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class BookmarkManagerTest {
    private final AtomicInteger changes = new AtomicInteger();
    private final BookmarkManager bookmarks = new BookmarkManager(changes::incrementAndGet);

    @Test
    void toggleAddsAndRemoves() {
        bookmarks.toggle(5);
        assertTrue(bookmarks.contains(5));
        bookmarks.toggle(5);
        assertFalse(bookmarks.contains(5));
        assertEquals(2, changes.get());
    }

    @Test
    void nextAndPreviousWrapAround() {
        bookmarks.toggle(3);
        bookmarks.toggle(10);
        assertEquals(OptionalInt.of(10), bookmarks.next(3));
        assertEquals(OptionalInt.of(3), bookmarks.next(10));
        assertEquals(OptionalInt.of(10), bookmarks.previous(3));
        assertEquals(OptionalInt.empty(), new BookmarkManager(() -> { }).next(0));
    }

    @Test
    void insertedLinesShiftBookmarksBelow() {
        bookmarks.toggle(2);
        bookmarks.toggle(8);
        bookmarks.shiftLines(4, 3);
        assertEquals(List.of(2, 11), List.copyOf(bookmarks.all()));
    }

    @Test
    void deletedLinesMergeIntoChangedLine() {
        bookmarks.toggle(2);
        bookmarks.toggle(5);
        bookmarks.toggle(9);
        bookmarks.shiftLines(3, -3);
        assertEquals(List.of(2, 3, 6), List.copyOf(bookmarks.all()));
    }

    @Test
    void pageLayoutCountsFiftyLinesPerPage() {
        assertEquals(1, PageLayout.pageCount(0));
        assertEquals(1, PageLayout.pageCount(50));
        assertEquals(3, PageLayout.pageCount(101));
        assertEquals(2, PageLayout.pageOfLine(50));
        assertEquals(100, PageLayout.firstLineOfPage(3));
    }

    @Test
    void emptyManagerHasNoNeighboursAndIgnoresShifts() {
        assertEquals(OptionalInt.empty(), bookmarks.next(0));
        assertEquals(OptionalInt.empty(), bookmarks.previous(0));
        bookmarks.shiftLines(0, 3);
        bookmarks.clear();
        assertEquals(0, changes.get());
    }

    @Test
    void shiftsThatChangeNothingAreSkipped() {
        bookmarks.toggle(2);
        bookmarks.shiftLines(1, 0);
        bookmarks.shiftLines(5, 2);
        assertEquals(List.of(2), List.copyOf(bookmarks.all()));
        assertEquals(1, changes.get());
        bookmarks.clear();
        assertFalse(bookmarks.contains(2));
        assertEquals(2, changes.get());
    }

    @Test
    void previousGoesBackAndWraps() {
        bookmarks.toggle(1);
        bookmarks.toggle(8);
        assertEquals(OptionalInt.of(1), bookmarks.previous(5));
        assertEquals(OptionalInt.of(8), bookmarks.previous(1));
        assertTrue(bookmarks.contains(8));
    }
}
