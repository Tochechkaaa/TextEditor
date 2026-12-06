package ua.kpi.editor.client.document;

// Логічна сторінка = фіксована кількість рядків
public final class PageLayout {
    public static final int LINES_PER_PAGE = 50;

    private PageLayout() {
    }

    public static int pageCount(int lineCount) {
        return Math.max(1, (lineCount + LINES_PER_PAGE - 1) / LINES_PER_PAGE);
    }

    public static int pageOfLine(int line) {
        return line / LINES_PER_PAGE + 1;
    }

    public static int firstLineOfPage(int page) {
        return (page - 1) * LINES_PER_PAGE;
    }
}
