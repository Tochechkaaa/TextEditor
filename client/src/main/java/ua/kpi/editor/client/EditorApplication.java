package ua.kpi.editor.client;

import javafx.application.Application;
import javafx.stage.Stage;
import ua.kpi.editor.client.ui.MainWindow;

public class EditorApplication extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        new MainWindow(stage).show();
    }
}
