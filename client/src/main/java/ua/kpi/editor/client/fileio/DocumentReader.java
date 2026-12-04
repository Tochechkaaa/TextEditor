package ua.kpi.editor.client.fileio;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

public class DocumentReader extends AbstractFileHandler<TextFile> {
    private static final long MAX_SIZE = 20L * 1024 * 1024;

    private final EncodingDetector detector = new EncodingDetector();

    @Override
    protected void checkPath(Path path) throws IOException {
        if (!Files.isRegularFile(path) || !Files.isReadable(path)) {
            throw new IOException("Файл недоступний для читання: " + path);
        }
        if (Files.size(path) > MAX_SIZE) {
            throw new IOException("Файл більший за 20 МБ");
        }
    }

    @Override
    protected TextFile process(Path path) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        TextEncoding encoding = detector.detect(bytes);

        int bomLength = encoding.withBom() ? Bom.forCharset(encoding.charset()).orElseThrow().bytes().length : 0;
        String raw = new String(Arrays.copyOfRange(bytes, bomLength, bytes.length), encoding.charset());

        String separator = raw.contains("\r\n") ? "\r\n" : "\n";
        String text = raw.replace("\r\n", "\n");
        return new TextFile(text, encoding, separator);
    }

    @Override
    protected String operationName() {
        return "Помилка читання";
    }
}
