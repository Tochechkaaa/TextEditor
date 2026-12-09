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

        return new TextFile(normalize(raw), encoding, dominantSeparator(raw));
    }

    // У файлі можуть бути змішані \r\n, \n і \r — в редакторі лишаємо тільки \n
    static String normalize(String raw) {
        return raw.replace("\r\n", "\n").replace('\r', '\n');
    }

    // При збереженні використовуємо той роздільник, якого у файлі найбільше
    static String dominantSeparator(String raw) {
        int crlf = 0;
        int lf = 0;
        int cr = 0;
        for (int i = 0; i < raw.length(); i++) {
            char ch = raw.charAt(i);
            if (ch == '\r' && i + 1 < raw.length() && raw.charAt(i + 1) == '\n') {
                crlf++;
                i++;
            } else if (ch == '\r') {
                cr++;
            } else if (ch == '\n') {
                lf++;
            }
        }
        if (crlf > 0 && crlf >= lf && crlf >= cr) {
            return "\r\n";
        }
        return cr > lf ? "\r" : "\n";
    }

    @Override
    protected String operationName() {
        return "Помилка читання";
    }
}
