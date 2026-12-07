package ua.kpi.editor.client.fileio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class EncodingDetectorTest {
    private static final String UKRAINIAN = "Текстовий редактор: підсвічування, закладки, макроси та сніппети. "
            + "Ґанок, їжак, єнот — перевірка українських літер у звичайному реченні.";

    private final EncodingDetector detector = new EncodingDetector();

    @Test
    void emptyFileIsUtf8() {
        TextEncoding encoding = detector.detect(new byte[0]);
        assertEquals(StandardCharsets.UTF_8, encoding.charset());
        assertFalse(encoding.withBom());
    }

    @Test
    void detectsUtf8WithoutBom() {
        TextEncoding encoding = detector.detect(UKRAINIAN.getBytes(StandardCharsets.UTF_8));
        assertEquals(StandardCharsets.UTF_8, encoding.charset());
        assertFalse(encoding.withBom());
    }

    @Test
    void detectsUtf8Bom() {
        byte[] bytes = withPrefix(Bom.UTF_8.bytes(), "abc".getBytes(StandardCharsets.UTF_8));
        TextEncoding encoding = detector.detect(bytes);
        assertEquals(StandardCharsets.UTF_8, encoding.charset());
        assertTrue(encoding.withBom());
    }

    @Test
    void detectsUtf16Boms() {
        assertEquals(StandardCharsets.UTF_16LE,
                detector.detect(withPrefix(Bom.UTF_16LE.bytes(), "a".getBytes(StandardCharsets.UTF_16LE))).charset());
        assertEquals(StandardCharsets.UTF_16BE,
                detector.detect(withPrefix(Bom.UTF_16BE.bytes(), "a".getBytes(StandardCharsets.UTF_16BE))).charset());
    }

    @Test
    void detectsWindows1251() {
        Charset cp1251 = Charset.forName("windows-1251");
        TextEncoding encoding = detector.detect(UKRAINIAN.getBytes(cp1251));
        assertEquals(cp1251, encoding.charset());
    }

    private static byte[] withPrefix(byte[] prefix, byte[] data) {
        byte[] result = new byte[prefix.length + data.length];
        System.arraycopy(prefix, 0, result, 0, prefix.length);
        System.arraycopy(data, 0, result, prefix.length, data.length);
        return result;
    }
}
