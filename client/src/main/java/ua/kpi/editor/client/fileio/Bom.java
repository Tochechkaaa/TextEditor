package ua.kpi.editor.client.fileio;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Optional;

public enum Bom {
    UTF_8(StandardCharsets.UTF_8, 0xEF, 0xBB, 0xBF),
    UTF_16BE(StandardCharsets.UTF_16BE, 0xFE, 0xFF),
    UTF_16LE(StandardCharsets.UTF_16LE, 0xFF, 0xFE);

    private final Charset charset;
    private final byte[] bytes;

    Bom(Charset charset, int... bytes) {
        this.charset = charset;
        this.bytes = new byte[bytes.length];
        for (int i = 0; i < bytes.length; i++) {
            this.bytes[i] = (byte) bytes[i];
        }
    }

    public Charset charset() {
        return charset;
    }

    public byte[] bytes() {
        return bytes.clone();
    }

    public static Optional<Bom> detect(byte[] data) {
        return Arrays.stream(values()).filter(bom -> bom.matches(data)).findFirst();
    }

    public static Optional<Bom> forCharset(Charset charset) {
        return Arrays.stream(values()).filter(bom -> bom.charset.equals(charset)).findFirst();
    }

    private boolean matches(byte[] data) {
        if (data.length < bytes.length) {
            return false;
        }
        return Arrays.equals(Arrays.copyOf(data, bytes.length), bytes);
    }
}
