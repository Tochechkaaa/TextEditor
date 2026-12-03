package ua.kpi.editor.client.fileio;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import org.mozilla.universalchardet.UniversalDetector;

public class EncodingDetector {
    private static final int SAMPLE_SIZE = 64 * 1024;
    private static final Charset FALLBACK = Charset.forName("windows-1251");

    public TextEncoding detect(byte[] bytes) {
        Optional<Bom> bom = Bom.detect(bytes);
        if (bom.isPresent()) {
            return new TextEncoding(bom.get().charset(), true);
        }
        return new TextEncoding(detectWithoutBom(bytes), false);
    }

    private Charset detectWithoutBom(byte[] bytes) {
        if (bytes.length == 0 || isValidUtf8(bytes)) {
            return StandardCharsets.UTF_8;
        }
        UniversalDetector detector = new UniversalDetector(null);
        detector.handleData(bytes, 0, Math.min(bytes.length, SAMPLE_SIZE));
        detector.dataEnd();
        String name = detector.getDetectedCharset();
        if (name == null || !Charset.isSupported(name)) {
            return FALLBACK;
        }
        return Charset.forName(name);
    }

    private boolean isValidUtf8(byte[] bytes) {
        try {
            StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes));
            return true;
        } catch (CharacterCodingException e) {
            return false;
        }
    }
}
