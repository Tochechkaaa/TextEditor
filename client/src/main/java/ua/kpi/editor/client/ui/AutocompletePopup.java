package ua.kpi.editor.client.ui;

import java.util.List;
import java.util.function.Consumer;
import javafx.scene.Node;
import javafx.scene.control.ListView;
import javafx.scene.input.MouseButton;
import javafx.stage.Popup;

public class AutocompletePopup {
    private final Popup popup = new Popup();
    private final ListView<String> list = new ListView<>();

    public AutocompletePopup() {
        list.setPrefSize(260, 180);
        list.setFocusTraversable(false);
        list.getStyleClass().add("autocomplete");
        list.getStylesheets().add(AutocompletePopup.class.getResource("editor.css").toExternalForm());
        popup.getContent().add(list);
        popup.setAutoHide(true);
    }

    public void show(Node owner, double screenX, double screenY, List<String> items) {
        list.getItems().setAll(items);
        list.getSelectionModel().selectFirst();
        list.scrollTo(0);
        if (!popup.isShowing()) {
            popup.show(owner, screenX, screenY);
        }
    }

    public void setOnChoose(Consumer<String> action) {
        list.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 2 && selected() != null) {
                action.accept(selected());
            }
        });
    }

    public String selected() {
        return list.getSelectionModel().getSelectedItem();
    }

    public void hide() {
        popup.hide();
    }

    public boolean isShowing() {
        return popup.isShowing();
    }

    public void moveSelection(int delta) {
        int size = list.getItems().size();
        if (size == 0) {
            return;
        }
        int index = Math.floorMod(list.getSelectionModel().getSelectedIndex() + delta, size);
        list.getSelectionModel().select(index);
        list.scrollTo(index);
    }
}
