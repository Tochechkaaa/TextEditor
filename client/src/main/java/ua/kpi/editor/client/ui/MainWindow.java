package ua.kpi.editor.client.ui;

import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class MainWindow {
    private final Stage stage;

    public MainWindow(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        BorderPane root = new BorderPane();

        stage.setTitle("Без назви — Текстовий редактор");
        stage.setScene(new Scene(root, 1000, 700));
        stage.show();
    }
}
