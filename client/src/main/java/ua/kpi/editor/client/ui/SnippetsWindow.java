package ua.kpi.editor.client.ui;

import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import ua.kpi.editor.client.remote.ServiceException;
import ua.kpi.editor.client.remote.Snippet;
import ua.kpi.editor.client.remote.SnippetService;

public class SnippetsWindow {
    private final SnippetService service;
    private final Runnable onChange;
    private final Stage stage = new Stage();
    private final TableView<Snippet> table = new TableView<>();
    private final TextField trigger = new TextField();
    private final ComboBox<String> language = new ComboBox<>();
    private final TextArea body = new TextArea();

    public SnippetsWindow(Window owner, SnippetService service, Runnable onChange) {
        this.service = service;
        this.onChange = onChange;
        stage.initOwner(owner);
        stage.initModality(Modality.WINDOW_MODAL);
        stage.setTitle("Сніппети");
        stage.setScene(createScene(owner));
    }

    public void show() {
        refresh();
        stage.show();
    }

    private Scene createScene(Window owner) {
        table.getColumns().add(column("Тригер", Snippet::trigger, 120));
        table.getColumns().add(column("Мова", Snippet::language, 80));
        table.getColumns().add(column("Текст", s -> s.body().replace('\n', ' '), 300));
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> fillForm(selected));

        language.getItems().addAll(Snippet.ANY_LANGUAGE, "java", "python");
        language.setValue(Snippet.ANY_LANGUAGE);
        body.setPrefRowCount(5);
        body.getStyleClass().add("snippet-body");

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(6);
        form.addRow(0, new Label("Тригер"), trigger);
        form.addRow(1, new Label("Мова"), language);
        form.addRow(2, new Label("Текст"), body);

        Button add = new Button("Додати");
        add.setOnAction(e -> save(false));
        Button update = new Button("Зберегти зміни");
        update.setOnAction(e -> save(true));
        Button delete = new Button("Видалити");
        delete.setOnAction(e -> delete());
        HBox buttons = new HBox(8, add, update, delete);

        BorderPane root = new BorderPane(table);
        root.setBottom(new BorderPane(form, null, null, buttons, null));
        BorderPane.setMargin(root.getBottom(), new Insets(10, 0, 0, 0));
        root.setPadding(new Insets(10));

        Scene scene = new Scene(root, 640, 480);
        scene.getStylesheets().addAll(owner.getScene().getStylesheets());
        return scene;
    }

    private static TableColumn<Snippet, String> column(
            String title, Function<Snippet, String> value, double width) {
        TableColumn<Snippet, String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new SimpleStringProperty(value.apply(cell.getValue())));
        column.setPrefWidth(width);
        return column;
    }

    private void refresh() {
        table.getItems().setAll(service.findAll());
        if (service.isOffline()) {
            stage.setTitle("Сніппети (офлайн, лише перегляд)");
        }
    }

    private void fillForm(Snippet snippet) {
        if (snippet != null) {
            trigger.setText(snippet.trigger());
            language.setValue(snippet.language());
            body.setText(snippet.body());
        }
    }

    private void save(boolean update) {
        Snippet selected = table.getSelectionModel().getSelectedItem();
        if (update && selected == null) {
            return;
        }
        Snippet snippet = new Snippet(update ? selected.id() : null,
                trigger.getText().trim(), body.getText(), language.getValue());
        try {
            if (update) {
                service.update(snippet);
            } else {
                service.create(snippet);
            }
            refresh();
            onChange.run();
        } catch (ServiceException e) {
            showError(e);
        }
    }

    private void delete() {
        Snippet selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        try {
            service.delete(selected.id());
            refresh();
            onChange.run();
        } catch (ServiceException e) {
            showError(e);
        }
    }

    private void showError(ServiceException e) {
        Alert alert = new Alert(Alert.AlertType.ERROR, e.getMessage());
        alert.initOwner(stage);
        alert.showAndWait();
    }
}
