package ua.kpi.editor.client.fileio;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public record TextEncoding(Charset charset, boolean withBom) {

    public static final TextEncoding DEFAULT = new TextEncoding(StandardCharsets.UTF_8, false);

    public String displayName() {
        return withBom ? charset.name() + " BOM" : charset.name();
    }
}
