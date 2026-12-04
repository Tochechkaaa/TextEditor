package ua.kpi.editor.client.fileio;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

public abstract class AbstractFileHandler<T> {

    // Шаблонний метод: перевірка -> обробка -> повідомлення про помилку
    public final T handle(Path path) throws IOException {
        checkPath(path);
        try {
            return process(path);
        } catch (NoSuchFileException e) {
            throw new IOException("Файл не знайдено: " + path, e);
        } catch (IOException e) {
            throw new IOException(operationName() + ": " + e.getMessage(), e);
        }
    }

    protected abstract void checkPath(Path path) throws IOException;

    protected abstract T process(Path path) throws IOException;

    protected abstract String operationName();
}
