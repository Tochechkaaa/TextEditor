package ua.kpi.editor.client.fileio;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

public class DocumentReader {
    private final EncodingDetector detector = new EncodingDetector();

    public TextFile read(Path path) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        TextEncoding encoding = detector.detect(bytes);

        int bomLength = encoding.withBom() ? Bom.forCharset(encoding.charset()).orElseThrow().bytes().length : 0;
        String raw = new String(Arrays.copyOfRange(bytes, bomLength, bytes.length), encoding.charset());

        String separator = raw.contains("\r\n") ? "\r\n" : "\n";
        String text = raw.replace("\r\n", "\n");
        return new TextFile(text, encoding, separator);
    }
}
