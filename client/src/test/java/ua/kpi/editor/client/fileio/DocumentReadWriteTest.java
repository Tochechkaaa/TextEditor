package ua.kpi.editor.client.fileio;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DocumentReadWriteTest {
    @TempDir
    Path dir;

    @Test
    void readNormalizesCrlfAndWriteRestoresIt() throws IOException {
        Path file = dir.resolve("crlf.txt");
        Files.writeString(file, "рядок 1\r\nрядок 2\r\n");

        TextFile loaded = new DocumentReader().handle(file);
        assertEquals("рядок 1\nрядок 2\n", loaded.text());
        assertEquals("\r\n", loaded.lineSeparator());

        new DocumentWriter(loaded).handle(file);
        assertEquals("рядок 1\r\nрядок 2\r\n", Files.readString(file));
    }

    @Test
    void bomIsKeptAfterSave() throws IOException {
        Path file = dir.resolve("bom.txt");
        byte[] original = concat(Bom.UTF_8.bytes(), "привіт".getBytes(StandardCharsets.UTF_8));
        Files.write(file, original);

        TextFile loaded = new DocumentReader().handle(file);
        assertEquals("привіт", loaded.text());

        new DocumentWriter(loaded).handle(file);
        assertArrayEquals(original, Files.readAllBytes(file));
    }

    @Test
    void windows1251IsKeptAfterSave() throws IOException {
        Charset cp1251 = Charset.forName("windows-1251");
        Path file = dir.resolve("cp1251.txt");
        String text = "Кодування Windows-1251 має зберігатися після редагування файлу в редакторі.";
        Files.write(file, text.getBytes(cp1251));

        TextFile loaded = new DocumentReader().handle(file);
        new DocumentWriter(new TextFile(loaded.text() + "!", loaded.encoding(), loaded.lineSeparator())).handle(file);

        assertEquals(text + "!", new String(Files.readAllBytes(file), cp1251));
    }

    @Test
    void mixedLineEndingsAreNormalized() throws IOException {
        Path file = dir.resolve("mixed.txt");
        Files.writeString(file, "a\r\nb\nc\rd\r\ne\r\n");

        TextFile loaded = new DocumentReader().handle(file);
        assertEquals("a\nb\nc\nd\ne\n", loaded.text());
        assertEquals("\r\n", loaded.lineSeparator());
    }

    @Test
    void missingFileGivesReadableError() {
        assertThrows(IOException.class, () -> new DocumentReader().handle(dir.resolve("absent.txt")));
    }

    private static byte[] concat(byte[] a, byte[] b) {
        byte[] result = new byte[a.length + b.length];
        System.arraycopy(a, 0, result, 0, a.length);
        System.arraycopy(b, 0, result, a.length, b.length);
        return result;
    }
}
