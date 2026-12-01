package ua.kpi.editor.client.ui;

import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import org.fxmisc.flowless.VirtualizedScrollPane;

public class MainWindow {
    private final Stage stage;
    private final EditorWidget editor = new EditorWidget();

    public MainWindow(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        BorderPane root = new BorderPane();
        root.setCenter(new VirtualizedScrollPane<>(editor));

        Scene scene = new Scene(root, 1000, 700);
        scene.getStylesheets().add(MainWindow.class.getResource("editor.css").toExternalForm());

        stage.setTitle("Без назви — Текстовий редактор");
        stage.setScene(scene);
        stage.show();
    }
}
