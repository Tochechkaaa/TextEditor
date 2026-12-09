package ua.kpi.editor.client.editing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import javafx.application.Platform;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

// Буфер обміну JavaFX доступний лише з потоку JavaFX
class ClipboardCommandsTest {

    @BeforeAll
    static void startJavaFx() {
        try {
            Platform.startup(() -> { });
        } catch (IllegalStateException alreadyStarted) {
            // інший тест уже запустив JavaFX
        }
    }

    private static <T> T onFxThread(Supplier<T> action) throws Exception {
        CompletableFuture<T> result = new CompletableFuture<>();
        Platform.runLater(() -> {
            try {
                result.complete(action.get());
            } catch (RuntimeException e) {
                result.completeExceptionally(e);
            }
        });
        return result.get(5, TimeUnit.SECONDS);
    }

    @Test
    void cutCopiesSelectionAndPasteInsertsIt() throws Exception {
        StringTextBuffer buffer = new StringTextBuffer("hello world");
        String result = onFxThread(() -> {
            new CutCommand(buffer, 0, 6).execute();
            new PasteCommand(buffer, 5, 5).execute();
            return buffer.toString();
        });
        assertEquals("worldhello ", result);
        assertTrue(onFxThread(PasteCommand::canPaste));
    }

    @Test
    void pastedLineEndingsAreNormalized() throws Exception {
        StringTextBuffer buffer = new StringTextBuffer("");
        String result = onFxThread(() -> {
            ClipboardContent content = new ClipboardContent();
            content.putString("a\r\nb\rc");
            Clipboard.getSystemClipboard().setContent(content);
            new PasteCommand(buffer, 0, 0).execute();
            Clipboard.getSystemClipboard().clear();
            new PasteCommand(buffer, 0, 0).execute();
            return buffer.toString();
        });
        assertEquals("a\nb\nc", result);
    }
}
