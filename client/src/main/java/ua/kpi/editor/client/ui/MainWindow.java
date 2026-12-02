package ua.kpi.editor.client.ui;

import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import org.fxmisc.flowless.VirtualizedScrollPane;
import ua.kpi.editor.client.document.Document;

public class MainWindow {
    private final Stage stage;
    private final Document document = new Document();
    private final EditorWidget editor = new EditorWidget();
    private final Label caretLabel = new Label("Рядок 1, стовпець 1");

    public MainWindow(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        MenuBar menuBar = new MenuBar(
                new Menu("Файл"), new Menu("Правка"), new Menu("Перехід"),
                new Menu("Макроси"), new Menu("Сніппети"));

        HBox statusBar = new HBox(caretLabel);
        statusBar.getStyleClass().add("status-bar");

        BorderPane root = new BorderPane();
        root.setTop(menuBar);
        root.setCenter(new VirtualizedScrollPane<>(editor));
        root.setBottom(statusBar);

        editor.caretPositionProperty().addListener((obs, oldPos, newPos) -> updateCaretLabel());
        editor.plainTextChanges().subscribe(change -> {
            if (!document.isModified()) {
                document.setModified(true);
                updateTitle();
            }
        });

        Scene scene = new Scene(root, 1000, 700);
        scene.getStylesheets().add(MainWindow.class.getResource("editor.css").toExternalForm());

        updateTitle();
        stage.setScene(scene);
        stage.show();
    }

    private void updateTitle() {
        String mark = document.isModified() ? "*" : "";
        stage.setTitle(mark + document.getName() + " — Текстовий редактор");
    }

    private void updateCaretLabel() {
        caretLabel.setText("Рядок %d, стовпець %d".formatted(
                editor.getCurrentParagraph() + 1, editor.getCaretColumn() + 1));
    }
}
