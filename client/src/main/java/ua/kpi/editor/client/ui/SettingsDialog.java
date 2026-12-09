package ua.kpi.editor.client.ui;

import javafx.collections.FXCollections;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Font;
import javafx.stage.Window;
import ua.kpi.editor.client.remote.EditorSettings;

public class SettingsDialog extends Dialog<EditorSettings> {
    private static final String LIGHT = "Світла";
    private static final String DARK = "Темна";

    public SettingsDialog(Window owner, EditorSettings current) {
        initOwner(owner);
        setTitle("Налаштування");
        setHeaderText(null);

        ComboBox<String> font = new ComboBox<>(FXCollections.observableArrayList(Font.getFamilies()));
        font.setEditable(true);
        font.setValue(current.fontFamily());
        Spinner<Integer> size = new Spinner<>(8, 48, current.fontSize());
        ChoiceBox<String> theme = new ChoiceBox<>(FXCollections.observableArrayList(LIGHT, DARK));
        theme.setValue(current.isDark() ? DARK : LIGHT);
        Spinner<Integer> tab = new Spinner<>(1, 8, current.tabSize());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.addRow(0, new Label("Шрифт"), font);
        grid.addRow(1, new Label("Розмір"), size);
        grid.addRow(2, new Label("Тема"), theme);
        grid.addRow(3, new Label("Відступ Tab, пробілів"), tab);

        getDialogPane().setContent(grid);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        setResultConverter(button -> button == ButtonType.OK
                ? new EditorSettings(font.getValue(), size.getValue(), DARK.equals(theme.getValue()) ? "dark" : "light",
                        tab.getValue())
                : null);
    }
}
