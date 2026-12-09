package ua.kpi.editor.client.ui;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.concurrent.CompletableFuture;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Separator;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.ToolBar;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.fxmisc.flowless.VirtualizedScrollPane;
import org.fxmisc.richtext.model.TwoDimensional.Bias;
import ua.kpi.editor.client.document.Document;
import ua.kpi.editor.client.document.DocumentEvent;
import ua.kpi.editor.client.document.EditorEventBus;
import ua.kpi.editor.client.document.PageLayout;
import ua.kpi.editor.client.editing.AutocompleteProvider;
import ua.kpi.editor.client.editing.CommandHistory;
import ua.kpi.editor.client.editing.DocumentWordsSource;
import ua.kpi.editor.client.editing.KeywordSource;
import ua.kpi.editor.client.editing.SnippetExpander;
import ua.kpi.editor.client.fileio.DocumentReader;
import ua.kpi.editor.client.fileio.DocumentWriter;
import ua.kpi.editor.client.fileio.TextEncoding;
import ua.kpi.editor.client.fileio.TextFile;
import ua.kpi.editor.client.highlighting.HighlightingStrategies;
import ua.kpi.editor.client.remote.EditorSettings;
import ua.kpi.editor.client.remote.LocalCache;
import ua.kpi.editor.client.remote.MacroService;
import ua.kpi.editor.client.remote.ServiceClient;
import ua.kpi.editor.client.remote.ServiceException;
import ua.kpi.editor.client.remote.SettingsService;
import ua.kpi.editor.client.remote.Snippet;
import ua.kpi.editor.client.remote.SnippetService;

public class MainWindow {
    private static final String UNDO_ICON = "M12.5 8c-2.65 0-5.05.99-6.9 2.6L2 7v9h9l-3.62-3.62c1.39-1.16 3.16-1.88 "
            + "5.12-1.88 3.54 0 6.55 2.31 7.6 5.5l2.37-.78C21.08 11.03 17.15 8 12.5 8z";
    private static final String REDO_ICON = "M18.4 10.6C16.55 8.99 14.15 8 11.5 8c-4.65 0-8.58 3.03-9.96 7.22L3.9 16c"
            + "1.05-3.19 4.05-5.5 7.6-5.5 1.95 0 3.73.72 5.12 1.88L13 16h9V7l-3.6 3.6z";
    private final Stage stage;
    private final EditorEventBus events = new EditorEventBus();
    private final Document document = new Document(events);
    private final CommandHistory history = new CommandHistory();
    private final EditorWidget editor = new EditorWidget(history);
    private final Button undoButton = iconButton("Скасувати", UNDO_ICON, "Скасувати (Ctrl+Z)", history::undo);
    private final Button redoButton = iconButton("Повторити", REDO_ICON, "Повторити (Ctrl+Y)", history::redo);
    private final Label caretLabel = new Label("Рядок 1, стовпець 1    Сторінка 1 з 1");
    private final Label encodingLabel = new Label();
    private final FileChooser fileChooser = new FileChooser();
    private final Label serviceLabel = new Label();
    private final ServiceClient serviceClient = new ServiceClient();
    private final SnippetService snippetService = new SnippetService(serviceClient, new LocalCache());
    private final SnippetExpander snippetExpander = new SnippetExpander();
    private List<Snippet> snippets = List.of();
    private final Label macroLabel = new Label();
    private final SettingsService settingsService = new SettingsService(serviceClient, new LocalCache());
    private EditorSettings settings = EditorSettings.DEFAULT;

    public MainWindow(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        MenuBar menuBar = new MenuBar(
                createFileMenu(), createEditMenu(), createNavigateMenu(),
                createMacroMenu(), createSnippetsMenu());

        HBox statusBar = new HBox(caretLabel, encodingLabel, serviceLabel, macroLabel);
        statusBar.getStyleClass().add("status-bar");
        macroLabel.getStyleClass().add("macro-indicator");

        BorderPane root = new BorderPane();
        root.setTop(new VBox(menuBar, createToolBar()));
        root.setCenter(new VirtualizedScrollPane<>(editor));
        root.setBottom(statusBar);

        editor.caretPositionProperty().addListener((obs, oldPos, newPos) -> updateCaretLabel());
        editor.plainTextChanges().subscribe(change -> {
            document.setModified(true);
            int line = editor.offsetToPosition(change.getPosition(), Bias.Forward).getMajor();
            int delta = countLines(change.getInserted()) - countLines(change.getRemoved());
            document.getBookmarks().shiftLines(line, delta);
        });
        events.subscribe(this::onDocumentEvent);
        editor.setSnippetExpander(snippetExpander);
        editor.setAutocomplete(new AutocompleteProvider(List.of(new KeywordSource(), new DocumentWordsSource())),
                document::getLanguage);
        reloadSnippets();
        CompletableFuture.supplyAsync(settingsService::load)
                .thenAccept(loaded -> Platform.runLater(() -> applySettings(loaded)));
        editor.setBookmarkChecker(document.getBookmarks()::contains);

        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Усі файли", "*.*"),
                new FileChooser.ExtensionFilter("Текст", "*.txt"),
                new FileChooser.ExtensionFilter("Java", "*.java"),
                new FileChooser.ExtensionFilter("Python", "*.py"));

        Scene scene = new Scene(root, 1000, 700);
        scene.getStylesheets().add(MainWindow.class.getResource("editor.css").toExternalForm());

        stage.setOnCloseRequest(e -> {
            if (!confirmDiscard()) {
                e.consume();
            }
        });

        updateTitle();
        updateEncodingLabel();
        editor.textProperty().addListener((obs, old, text) -> Platform.runLater(this::updateUndoButtons));
        updateUndoButtons();
        stage.setScene(scene);
        stage.show();
    }

    private ToolBar createToolBar() {
        return new ToolBar(
                toolButton("Новий", "Новий файл (Ctrl+N)", this::newDocument),
                toolButton("Відкрити", "Відкрити файл (Ctrl+O)", this::openDocument),
                toolButton("Зберегти", "Зберегти (Ctrl+S)", this::saveDocument),
                new Separator(),
                undoButton,
                redoButton,
                new Separator(),
                toolButton("Вирізати", "Вирізати (Ctrl+X)", editor::cut),
                toolButton("Копіювати", "Копіювати (Ctrl+C)", editor::copy),
                toolButton("Вставити", "Вставити (Ctrl+V)", editor::paste));
    }

    private Button iconButton(String text, String svg, String hint, Runnable action) {
        SVGPath icon = new SVGPath();
        icon.setContent(svg);
        icon.getStyleClass().add("tool-icon");
        Button button = toolButton(text, hint, action);
        button.setGraphic(icon);
        return button;
    }

    // Кнопки активні лише коли є що скасувати чи повторити
    private void updateUndoButtons() {
        undoButton.setDisable(!history.canUndo());
        redoButton.setDisable(!history.canRedo());
    }

    private Button toolButton(String text, String hint, Runnable action) {
        Button button = new Button(text);
        button.setTooltip(new Tooltip(hint));
        button.setFocusTraversable(false);
        button.getStyleClass().add("tool-button");
        button.setOnAction(e -> {
            action.run();
            editor.requestFocus();
        });
        return button;
    }

    private Menu createFileMenu() {
        MenuItem newFile = new MenuItem("Новий");
        newFile.setAccelerator(KeyCombination.keyCombination("Shortcut+N"));
        newFile.setOnAction(e -> newDocument());

        MenuItem open = new MenuItem("Відкрити…");
        open.setAccelerator(KeyCombination.keyCombination("Shortcut+O"));
        open.setOnAction(e -> openDocument());

        MenuItem save = new MenuItem("Зберегти");
        save.setAccelerator(KeyCombination.keyCombination("Shortcut+S"));
        save.setOnAction(e -> saveDocument());

        MenuItem saveAs = new MenuItem("Зберегти як…");
        saveAs.setAccelerator(KeyCombination.keyCombination("Shortcut+Shift+S"));
        saveAs.setOnAction(e -> saveDocumentAs());

        MenuItem preferences = new MenuItem("Налаштування…");
        preferences.setAccelerator(KeyCombination.keyCombination("Shortcut+Comma"));
        preferences.setOnAction(e -> editSettings());

        MenuItem exit = new MenuItem("Вихід");
        exit.setOnAction(e -> {
            if (confirmDiscard()) {
                stage.close();
            }
        });

        return new Menu("Файл", null, newFile, open, save, saveAs, new SeparatorMenuItem(),
                preferences, new SeparatorMenuItem(), exit);
    }

    private Menu createEditMenu() {
        MenuItem undo = new MenuItem("Скасувати");
        undo.setAccelerator(KeyCombination.keyCombination("Shortcut+Z"));
        undo.setOnAction(e -> history.undo());

        MenuItem redo = new MenuItem("Повторити");
        redo.setAccelerator(KeyCombination.keyCombination("Shortcut+Y"));
        redo.setOnAction(e -> history.redo());

        MenuItem cut = new MenuItem("Вирізати");
        cut.setAccelerator(KeyCombination.keyCombination("Shortcut+X"));
        cut.setOnAction(e -> editor.cut());

        MenuItem copy = new MenuItem("Копіювати");
        copy.setAccelerator(KeyCombination.keyCombination("Shortcut+C"));
        copy.setOnAction(e -> editor.copy());

        MenuItem paste = new MenuItem("Вставити");
        paste.setAccelerator(KeyCombination.keyCombination("Shortcut+V"));
        paste.setOnAction(e -> editor.paste());

        return new Menu("Правка", null, undo, redo, new SeparatorMenuItem(), cut, copy, paste);
    }

    private Menu createNavigateMenu() {
        MenuItem toggleBookmark = new MenuItem("Поставити / зняти закладку");
        toggleBookmark.setAccelerator(KeyCombination.keyCombination("Shortcut+F2"));
        toggleBookmark.setOnAction(e -> document.getBookmarks().toggle(editor.getCurrentParagraph()));

        MenuItem nextBookmark = new MenuItem("Наступна закладка");
        nextBookmark.setAccelerator(KeyCombination.keyCombination("F2"));
        nextBookmark.setOnAction(e ->
                document.getBookmarks().next(editor.getCurrentParagraph()).ifPresent(this::goToLine));

        MenuItem previousBookmark = new MenuItem("Попередня закладка");
        previousBookmark.setAccelerator(KeyCombination.keyCombination("Shift+F2"));
        previousBookmark.setOnAction(e ->
                document.getBookmarks().previous(editor.getCurrentParagraph()).ifPresent(this::goToLine));

        MenuItem goToLine = new MenuItem("Перейти до рядка…");
        goToLine.setAccelerator(KeyCombination.keyCombination("Shortcut+G"));
        goToLine.setOnAction(e -> askNumber("Перехід до рядка", "Рядок", editor.getParagraphs().size())
                .ifPresent(line -> goToLine(line - 1)));

        MenuItem goToPage = new MenuItem("Перейти до сторінки…");
        goToPage.setAccelerator(KeyCombination.keyCombination("Shortcut+Shift+G"));
        goToPage.setOnAction(e -> askNumber("Перехід до сторінки", "Сторінка",
                PageLayout.pageCount(editor.getParagraphs().size()))
                .ifPresent(page -> goToLine(PageLayout.firstLineOfPage(page))));

        return new Menu("Перехід", null, goToLine, goToPage, new SeparatorMenuItem(),
                toggleBookmark, nextBookmark, previousBookmark);
    }

    private void editSettings() {
        new SettingsDialog(stage, settings).showAndWait().ifPresent(changed -> {
            applySettings(changed);
            try {
                settingsService.save(changed);
            } catch (ServiceException e) {
                serviceLabel.setText("Сервіс: офлайн (налаштування збережено локально)");
            }
        });
    }

    private void applySettings(EditorSettings newSettings) {
        settings = newSettings;
        editor.setStyle("-fx-font-family: \"%s\"; -fx-font-size: %dpx;"
                .formatted(newSettings.fontFamily(), newSettings.fontSize()));
        editor.setTabSize(newSettings.tabSize());
        String dark = MainWindow.class.getResource("dark.css").toExternalForm();
        var sheets = stage.getScene().getStylesheets();
        sheets.remove(dark);
        if (newSettings.isDark()) {
            sheets.add(dark);
        }
    }

    private Menu createMacroMenu() {
        MacroService macros = new MacroService(serviceClient, new LocalCache());
        return new MacroMenu(stage, editor, history, macros, macroLabel).create();
    }

    private Menu createSnippetsMenu() {
        MenuItem manage = new MenuItem("Керування сніппетами…");
        manage.setOnAction(e -> new SnippetsWindow(stage, snippetService, this::reloadSnippets).show());

        MenuItem hint = new MenuItem("Розгорнути: введіть тригер і натисніть Tab");
        hint.setDisable(true);

        return new Menu("Сніппети", null, manage, hint);
    }

    private void newDocument() {
        if (!confirmDiscard()) {
            return;
        }
        document.setPath(null);
        document.setEncoding(TextEncoding.DEFAULT);
        document.setLineSeparator(System.lineSeparator());
        showText("");
    }

    private void openDocument() {
        if (!confirmDiscard()) {
            return;
        }
        File file = fileChooser.showOpenDialog(stage);
        if (file == null) {
            return;
        }
        try {
            TextFile loaded = new DocumentReader().handle(file.toPath());
            document.setPath(file.toPath());
            document.setEncoding(loaded.encoding());
            document.setLineSeparator(loaded.lineSeparator());
            showText(loaded.text());
        } catch (IOException e) {
            showError("Не вдалося відкрити файл " + file.getName(), e);
        }
    }

    private boolean saveDocument() {
        if (document.getPath() == null) {
            return saveDocumentAs();
        }
        return writeTo(document.getPath());
    }

    private boolean saveDocumentAs() {
        File file = fileChooser.showSaveDialog(stage);
        if (file == null || !writeTo(file.toPath())) {
            return false;
        }
        document.setPath(file.toPath());
        return true;
    }

    private boolean writeTo(Path path) {
        try {
            new DocumentWriter(new TextFile(
                    editor.getText(), document.getEncoding(), document.getLineSeparator())).handle(path);
            document.setModified(false);
            return true;
        } catch (IOException e) {
            showError("Не вдалося зберегти файл " + path.getFileName(), e);
            return false;
        }
    }

    // true, якщо можна закрити поточний текст
    private boolean confirmDiscard() {
        if (!document.isModified()) {
            return true;
        }
        ButtonType save = new ButtonType("Зберегти", ButtonBar.ButtonData.YES);
        ButtonType discard = new ButtonType("Не зберігати", ButtonBar.ButtonData.NO);
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Зберегти зміни у файлі " + document.getName() + "?", save, discard, ButtonType.CANCEL);
        alert.initOwner(stage);
        Optional<ButtonType> answer = alert.showAndWait();
        if (answer.isEmpty() || answer.get() == ButtonType.CANCEL) {
            return false;
        }
        return answer.get() == discard || saveDocument();
    }

    private void showText(String text) {
        editor.replaceText(text);
        editor.moveTo(0);
        editor.requestFollowCaret();
        history.clear();
        document.getBookmarks().clear();
        document.setModified(false);
    }

    // Число від 1 до max або порожньо, якщо користувач скасував
    private OptionalInt askNumber(String title, String label, int max) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.initOwner(stage);
        dialog.setTitle(title);
        dialog.setHeaderText(null);
        dialog.setContentText(label + " (1–" + max + "):");
        Optional<String> answer = dialog.showAndWait();
        if (answer.isEmpty()) {
            return OptionalInt.empty();
        }
        try {
            int number = Integer.parseInt(answer.get().trim());
            if (number >= 1 && number <= max) {
                return OptionalInt.of(number);
            }
        } catch (NumberFormatException e) {
            // нижче покажемо ту саму помилку
        }
        showError("Некоректне значення", new IllegalArgumentException("Введіть число від 1 до " + max));
        return OptionalInt.empty();
    }

    private void goToLine(int line) {
        editor.moveTo(line, 0);
        editor.requestFollowCaret();
        editor.requestFocus();
    }

    private static int countLines(String text) {
        return (int) text.chars().filter(ch -> ch == '\n').count();
    }

    // Сніппети вантажаться у фоні, щоб не блокувати вікно
    private void reloadSnippets() {
        CompletableFuture.supplyAsync(snippetService::findAll).thenAccept(loaded -> Platform.runLater(() -> {
            snippets = loaded;
            serviceLabel.setText(snippetService.isOffline() ? "Сервіс: офлайн" : "Сервіс: онлайн");
            applySnippets();
        }));
    }

    private void applySnippets() {
        Map<String, String> bodies = new HashMap<>();
        snippets.stream().filter(s -> Snippet.ANY_LANGUAGE.equals(s.language()))
                .forEach(s -> bodies.put(s.trigger(), s.body()));
        snippets.stream().filter(s -> s.language().equalsIgnoreCase(document.getLanguage()))
                .forEach(s -> bodies.put(s.trigger(), s.body()));
        snippetExpander.setSnippets(bodies);
    }

    private void showError(String message, Exception e) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message + "\n" + e.getMessage());
        alert.initOwner(stage);
        alert.showAndWait();
    }

    private void onDocumentEvent(DocumentEvent event, Document source) {
        switch (event) {
            case PATH_CHANGED -> {
                updateTitle();
                editor.setHighlightingStrategy(HighlightingStrategies.forPath(source.getPath()));
                applySnippets();
            }
            case MODIFIED_CHANGED -> updateTitle();
            case ENCODING_CHANGED -> updateEncodingLabel();
            case BOOKMARKS_CHANGED -> editor.refreshGutter();
        }
    }

    private void updateTitle() {
        String mark = document.isModified() ? "*" : "";
        stage.setTitle(mark + document.getName() + " — Текстовий редактор");
    }

    private void updateEncodingLabel() {
        encodingLabel.setText(document.getEncoding().displayName());
    }

    private void updateCaretLabel() {
        int line = editor.getCurrentParagraph();
        caretLabel.setText("Рядок %d, стовпець %d    Сторінка %d з %d".formatted(
                line + 1, editor.getCaretColumn() + 1,
                PageLayout.pageOfLine(line), PageLayout.pageCount(editor.getParagraphs().size())));
    }
}
