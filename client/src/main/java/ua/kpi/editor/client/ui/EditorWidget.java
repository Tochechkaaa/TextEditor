package ua.kpi.editor.client.ui;

import static javafx.scene.input.KeyCode.BACK_SPACE;
import static javafx.scene.input.KeyCode.DELETE;
import static javafx.scene.input.KeyCode.DOWN;
import static javafx.scene.input.KeyCode.ENTER;
import static javafx.scene.input.KeyCode.ESCAPE;
import static javafx.scene.input.KeyCode.SPACE;
import static javafx.scene.input.KeyCode.TAB;
import static javafx.scene.input.KeyCode.UP;
import static javafx.scene.input.KeyCode.Y;
import static javafx.scene.input.KeyCode.Z;
import static javafx.scene.input.KeyCombination.SHORTCUT_DOWN;
import static org.fxmisc.wellbehaved.event.EventPattern.keyPressed;
import static org.fxmisc.wellbehaved.event.EventPattern.keyTyped;

import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.IntFunction;
import java.util.function.IntPredicate;
import java.util.function.Supplier;
import javafx.concurrent.Task;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.IndexRange;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.shape.Circle;
import org.fxmisc.richtext.CodeArea;
import org.fxmisc.richtext.LineNumberFactory;
import org.fxmisc.richtext.model.StyleSpans;
import org.fxmisc.richtext.util.UndoUtils;
import org.fxmisc.wellbehaved.event.InputHandler.Result;
import org.fxmisc.wellbehaved.event.InputMap;
import org.fxmisc.wellbehaved.event.Nodes;
import ua.kpi.editor.client.editing.AutocompleteProvider;
import ua.kpi.editor.client.editing.CommandHistory;
import ua.kpi.editor.client.editing.CutCommand;
import ua.kpi.editor.client.editing.DeleteTextCommand;
import ua.kpi.editor.client.editing.InsertTextCommand;
import ua.kpi.editor.client.editing.PasteCommand;
import ua.kpi.editor.client.editing.ReplaceTextCommand;
import ua.kpi.editor.client.editing.SnippetExpander;
import ua.kpi.editor.client.editing.TextBuffer;
import ua.kpi.editor.client.highlighting.HighlightingStrategy;
import ua.kpi.editor.client.highlighting.PlainTextHighlighting;

public class EditorWidget extends CodeArea implements TextBuffer {
    private final CommandHistory history;
    private SnippetExpander snippets = new SnippetExpander();
    private final AutocompletePopup hints = new AutocompletePopup();
    private AutocompleteProvider autocomplete = new AutocompleteProvider(List.of());
    private Supplier<String> language = () -> "text";
    private int tabSize = 4;
    private final IntFunction<Node> lineNumbers = LineNumberFactory.get(this);
    private IntPredicate bookmarked = line -> false;
    private HighlightingStrategy highlighting = new PlainTextHighlighting();
    private final ExecutorService highlightExecutor = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "highlighting");
        thread.setDaemon(true);
        return thread;
    });

    public EditorWidget(CommandHistory history) {
        this.history = history;
        hints.setOnChoose(this::acceptHint);
        setParagraphGraphicFactory(this::createGutter);
        setUndoManager(UndoUtils.noOpUndoManager());
        setOnSelectionDropped(e -> { });
        getStyleClass().add("editor");

        // Усі зміни тексту з клавіатури йдуть через команди
        Nodes.addInputMap(this, InputMap.sequence(
                InputMap.process(keyTyped(), this::onKeyTyped),
                InputMap.consumeWhen(keyPressed(ENTER), hints::isShowing, e -> acceptHint(hints.selected())),
                InputMap.consumeWhen(keyPressed(TAB), hints::isShowing, e -> acceptHint(hints.selected())),
                InputMap.consume(keyPressed(ENTER), e -> typeText("\n")),
                InputMap.consume(keyPressed(TAB), e -> onTab()),
                InputMap.consume(keyPressed(BACK_SPACE), e -> {
                    deleteBackward();
                    refreshHints();
                }),
                InputMap.consume(keyPressed(BACK_SPACE, SHORTCUT_DOWN), e -> deleteBackward()),
                InputMap.consume(keyPressed(DELETE), e -> deleteForward()),
                InputMap.consume(keyPressed(DELETE, SHORTCUT_DOWN), e -> deleteForward()),
                InputMap.consume(keyPressed(Z, SHORTCUT_DOWN), e -> history.undo()),
                InputMap.consume(keyPressed(Y, SHORTCUT_DOWN), e -> history.redo()),
                InputMap.consume(keyPressed(SPACE, SHORTCUT_DOWN), e -> showHints()),
                InputMap.consumeWhen(keyPressed(UP), hints::isShowing, e -> hints.moveSelection(-1)),
                InputMap.consumeWhen(keyPressed(DOWN), hints::isShowing, e -> hints.moveSelection(1)),
                InputMap.consumeWhen(keyPressed(ESCAPE), hints::isShowing, e -> hints.hide())));

        // Підсвічування у фоновому потоці, коли користувач зробив паузу
        multiPlainChanges()
                .successionEnds(Duration.ofMillis(150))
                .retainLatestUntilLater(highlightExecutor)
                .supplyTask(this::highlightAsync)
                .awaitLatest(multiPlainChanges())
                .filterMap(result -> result.isSuccess() ? Optional.of(result.get()) : Optional.empty())
                .subscribe(this::applyStyles);
    }

    public void setBookmarkChecker(IntPredicate checker) {
        bookmarked = checker;
        refreshGutter();
    }

    public void refreshGutter() {
        setParagraphGraphicFactory(null);
        setParagraphGraphicFactory(this::createGutter);
    }

    public void setTabSize(int spaces) {
        tabSize = spaces;
    }

    public void setAutocomplete(AutocompleteProvider provider, Supplier<String> languageSupplier) {
        autocomplete = provider;
        language = languageSupplier;
    }

    public void setSnippetExpander(SnippetExpander expander) {
        snippets = expander;
    }

    public void setHighlightingStrategy(HighlightingStrategy strategy) {
        highlighting = strategy;
        applyHighlighting();
    }

    public void typeText(String text) {
        IndexRange selection = getSelection();
        if (selection.getLength() == 0) {
            history.execute(new InsertTextCommand(this, getCaretPosition(), text));
        } else {
            history.execute(new ReplaceTextCommand(this, selection.getStart(), selection.getEnd(), text));
        }
    }

    @Override
    public void cut() {
        IndexRange selection = getSelection();
        if (selection.getLength() > 0) {
            history.execute(new CutCommand(this, selection.getStart(), selection.getEnd()));
        }
    }

    @Override
    public void paste() {
        if (PasteCommand.canPaste()) {
            IndexRange selection = getSelection();
            history.execute(new PasteCommand(this, selection.getStart(), selection.getEnd()));
        }
    }

    @Override
    public void insert(int position, String text) {
        insertText(position, text);
        moveTo(position + text.length());
        requestFollowCaret();
    }

    @Override
    public int caret() {
        return getCaretPosition();
    }

    @Override
    public void placeCaret(int position) {
        moveTo(Math.min(position, getLength()));
        requestFollowCaret();
    }

    @Override
    public int textLength() {
        return getLength();
    }

    @Override
    public void delete(int start, int end) {
        deleteText(start, end);
        moveTo(start);
        requestFollowCaret();
    }

    // Номер рядка + позначка закладки
    private Node createGutter(int line) {
        Circle marker = new Circle(4);
        marker.getStyleClass().add("bookmark-marker");
        marker.setVisible(bookmarked.test(line));
        HBox gutter = new HBox(4, marker, lineNumbers.apply(line));
        gutter.setAlignment(Pos.CENTER_LEFT);
        gutter.getStyleClass().add("gutter");
        return gutter;
    }

    private Task<StyleSpans<Collection<String>>> highlightAsync() {
        String text = getText();
        HighlightingStrategy strategy = highlighting;
        Task<StyleSpans<Collection<String>>> task = new Task<>() {
            @Override
            protected StyleSpans<Collection<String>> call() {
                return strategy.highlight(text);
            }
        };
        highlightExecutor.execute(task);
        return task;
    }

    private void applyStyles(StyleSpans<Collection<String>> spans) {
        if (spans.length() == getLength() && getLength() > 0) {
            setStyleSpans(0, spans);
        }
    }

    private void applyHighlighting() {
        if (getLength() > 0) {
            setStyleSpans(0, highlighting.highlight(getText()));
        }
    }

    private void showHints() {
        String text = getText();
        String prefix = AutocompleteProvider.wordBefore(text, getCaretPosition());
        List<String> items = autocomplete.suggest(prefix, text, language.get());
        var caret = getCaretBounds();
        if (items.isEmpty() || caret.isEmpty()) {
            hints.hide();
            return;
        }
        hints.show(this, caret.get().getMinX(), caret.get().getMaxY(), items);
    }

    private void refreshHints() {
        if (hints.isShowing()) {
            showHints();
        }
    }

    // Замінює початок слова вибраною підказкою
    private void acceptHint(String hint) {
        hints.hide();
        if (hint == null) {
            return;
        }
        int caret = getCaretPosition();
        String prefix = AutocompleteProvider.wordBefore(getText(0, caret), caret);
        history.execute(new ReplaceTextCommand(this, caret - prefix.length(), caret, hint));
    }

    private void onTab() {
        if (getSelection().getLength() == 0) {
            var expansion = snippets.createExpansion(this, getText(0, getCaretPosition()), getCaretPosition());
            if (expansion.isPresent()) {
                history.execute(expansion.get());
                return;
            }
        }
        typeText(" ".repeat(tabSize));
    }

    private Result onKeyTyped(KeyEvent event) {
        String ch = event.getCharacter();
        boolean shortcut = event.isControlDown() && !event.isAltDown() || event.isMetaDown();
        if (ch.isEmpty() || Character.isISOControl(ch.charAt(0)) || shortcut) {
            return Result.PROCEED;
        }
        typeText(ch);
        refreshHints();
        return Result.CONSUME;
    }

    private void deleteBackward() {
        IndexRange selection = getSelection();
        if (selection.getLength() > 0) {
            history.execute(new DeleteTextCommand(this, selection.getStart(), selection.getEnd()));
        } else if (getCaretPosition() > 0) {
            history.execute(new DeleteTextCommand(this, getCaretPosition() - 1, getCaretPosition()));
        }
    }

    private void deleteForward() {
        IndexRange selection = getSelection();
        if (selection.getLength() > 0) {
            history.execute(new DeleteTextCommand(this, selection.getStart(), selection.getEnd()));
        } else if (getCaretPosition() < getLength()) {
            history.execute(new DeleteTextCommand(this, getCaretPosition(), getCaretPosition() + 1));
        }
    }
}
