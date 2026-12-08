package ua.kpi.editor.client.ui;

import java.util.List;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TextInputDialog;
import javafx.scene.input.KeyCombination;
import javafx.stage.Window;
import ua.kpi.editor.client.editing.CommandHistory;
import ua.kpi.editor.client.editing.MacroPlayer;
import ua.kpi.editor.client.editing.MacroRecorder;
import ua.kpi.editor.client.editing.RecordedEdit;
import ua.kpi.editor.client.remote.Macro;
import ua.kpi.editor.client.remote.MacroService;
import ua.kpi.editor.client.remote.ServiceException;

// Меню «Макроси»: запис, відтворення, збереження на сервісі
public class MacroMenu {
    private final Window owner;
    private final EditorWidget editor;
    private final MacroService service;
    private final MacroRecorder recorder = new MacroRecorder();
    private final MacroPlayer player;
    private final Label indicator;
    private List<RecordedEdit> lastMacro = List.of();

    public MacroMenu(Window owner, EditorWidget editor, CommandHistory history, MacroService service, Label indicator) {
        this.owner = owner;
        this.editor = editor;
        this.service = service;
        this.indicator = indicator;
        this.player = new MacroPlayer(editor, history);
        history.addListener(recorder::record);
    }

    public Menu create() {
        MenuItem record = new MenuItem("Почати запис");
        record.setAccelerator(KeyCombination.keyCombination("Shortcut+Shift+R"));
        MenuItem stop = new MenuItem("Зупинити запис");
        stop.setAccelerator(KeyCombination.keyCombination("Shortcut+Shift+T"));
        stop.setDisable(true);

        record.setOnAction(e -> {
            recorder.start(editor.getCaretPosition());
            indicator.setText("● Запис макросу");
            record.setDisable(true);
            stop.setDisable(false);
        });
        stop.setOnAction(e -> {
            lastMacro = recorder.stop();
            indicator.setText("");
            record.setDisable(false);
            stop.setDisable(true);
        });

        MenuItem play = new MenuItem("Відтворити останній");
        play.setAccelerator(KeyCombination.keyCombination("Shortcut+Shift+P"));
        play.setOnAction(e -> play(lastMacro));

        MenuItem save = new MenuItem("Зберегти останній…");
        save.setOnAction(e -> saveLast());

        MenuItem list = new MenuItem("Список макросів…");
        list.setOnAction(e -> chooseAndPlay());

        return new Menu("Макроси", null, record, stop, new SeparatorMenuItem(), play, save, list);
    }

    private void play(List<RecordedEdit> steps) {
        if (!player.play(steps, editor.getCaretPosition())) {
            showInfo("Макрос порожній або не вміщається в текст від поточної позиції");
        }
        editor.requestFocus();
    }

    private void saveLast() {
        if (lastMacro.isEmpty()) {
            showInfo("Спочатку запишіть макрос");
            return;
        }
        TextInputDialog dialog = new TextInputDialog();
        dialog.initOwner(owner);
        dialog.setTitle("Збереження макросу");
        dialog.setHeaderText(null);
        dialog.setContentText("Назва:");
        Optional<String> name = dialog.showAndWait().map(String::trim).filter(s -> !s.isEmpty());
        if (name.isEmpty()) {
            return;
        }
        try {
            service.save(name.get(), lastMacro);
        } catch (ServiceException e) {
            showInfo("Не вдалося зберегти: " + e.getMessage());
        }
    }

    private void chooseAndPlay() {
        List<Macro> macros = service.findAll();
        if (macros.isEmpty()) {
            showInfo("Збережених макросів немає");
            return;
        }
        ChoiceDialog<String> dialog = new ChoiceDialog<>(macros.get(0).name(),
                macros.stream().map(Macro::name).toList());
        dialog.initOwner(owner);
        dialog.setTitle("Макроси");
        dialog.setHeaderText(null);
        dialog.setContentText("Відтворити:");
        dialog.showAndWait().flatMap(name -> macros.stream().filter(m -> m.name().equals(name)).findFirst())
                .ifPresent(macro -> play(MacroService.toEdits(macro)));
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        alert.initOwner(owner);
        alert.showAndWait();
    }
}
