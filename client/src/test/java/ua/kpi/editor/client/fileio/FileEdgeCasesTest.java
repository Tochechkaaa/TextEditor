package ua.kpi.editor.client.fileio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileEdgeCasesTest {

    @TempDir
    Path dir;

    @Test
    void dominantSeparatorIsChosenByCount() {
        assertEquals("\n", DocumentReader.dominantSeparator(""));
        assertEquals("\n", DocumentReader.dominantSeparator("a\nb\nc\r\n"));
        assertEquals("\r", DocumentReader.dominantSeparator("a\rb\rc"));
        assertEquals("\r\n", DocumentReader.dominantSeparator("a\r\nb\r\nc\n"));
        assertEquals("\n", DocumentReader.dominantSeparator("a\r\n\n\n"));
    }

    @Test
    void directoryCannotBeOpened() {
        IOException e = assertThrows(IOException.class, () -> new DocumentReader().handle(dir));
        assertTrue(e.getMessage().startsWith("Файл недоступний"));
    }

    @Test
    void saveIntoMissingFolderIsRefused() {
        TextFile file = new TextFile("x", TextEncoding.DEFAULT, "\n");
        IOException e = assertThrows(IOException.class,
                () -> new DocumentWriter(file).handle(dir.resolve("missing").resolve("a.txt")));
        assertTrue(e.getMessage().startsWith("Немає доступу"));
    }

    @Test
    void readOnlyFileIsNotOverwritten() throws IOException {
        Path target = Files.writeString(dir.resolve("ro.txt"), "old");
        assertTrue(target.toFile().setReadOnly());
        TextFile file = new TextFile("new", TextEncoding.DEFAULT, "\n");
        assertEquals("Файл доступний лише для читання",
                assertThrows(IOException.class, () -> new DocumentWriter(file).handle(target)).getMessage());
        assertEquals("old", Files.readString(target));
        assertTrue(target.toFile().setWritable(true));
    }

    @Test
    void failureWhileWritingIsWrapped() throws IOException {
        Path folder = Files.createDirectory(dir.resolve("busy"));
        Files.writeString(folder.resolve("inner.txt"), "x");
        TextFile file = new TextFile("text", TextEncoding.DEFAULT, "\n");
        IOException e = assertThrows(IOException.class, () -> new DocumentWriter(file).handle(folder));
        assertTrue(e.getMessage().startsWith("Помилка запису"));
    }

    @Test
    void utf16WithBomRoundTrip() throws IOException {
        Path target = dir.resolve("u16.txt");
        TextEncoding encoding = new TextEncoding(StandardCharsets.UTF_16LE, true);
        new DocumentWriter(new TextFile("рядок\nдругий", encoding, "\r\n")).handle(target);

        TextFile loaded = new DocumentReader().handle(target);
        assertEquals("рядок\nдругий", loaded.text());
        assertEquals("UTF-16LE BOM", loaded.encoding().displayName());
        assertEquals("UTF-8", TextEncoding.DEFAULT.displayName());
    }

    @Test
    void unknownBytesFallBackToWindows1251() {
        byte[] bytes = {(byte) 0x81, (byte) 0x8d, (byte) 0x8f, (byte) 0x90};
        assertEquals("windows-1251", new EncodingDetector().detect(bytes).charset().name());
    }

    @Test
    void filesOverTwentyMegabytesAreRefused() throws IOException {
        Path big = dir.resolve("big.txt");
        try (RandomAccessFile file = new RandomAccessFile(big.toFile(), "rw")) {
            file.setLength(21L * 1024 * 1024);
        }
        assertEquals("Файл більший за 20 МБ",
                assertThrows(IOException.class, () -> new DocumentReader().handle(big)).getMessage());
    }
}
