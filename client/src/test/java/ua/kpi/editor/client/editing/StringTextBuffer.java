package ua.kpi.editor.client.editing;

class StringTextBuffer implements TextBuffer {
    private final StringBuilder text;
    private int caret;

    StringTextBuffer(String initial) {
        text = new StringBuilder(initial);
    }

    @Override
    public void insert(int position, String value) {
        text.insert(position, value);
    }

    @Override
    public void delete(int start, int end) {
        text.delete(start, end);
    }

    @Override
    public String getText(int start, int end) {
        return text.substring(start, end);
    }

    @Override
    public int textLength() {
        return text.length();
    }

    @Override
    public int caret() {
        return caret;
    }

    @Override
    public void placeCaret(int position) {
        caret = position;
    }

    @Override
    public String toString() {
        return text.toString();
    }
}
