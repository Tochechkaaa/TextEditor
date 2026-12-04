package ua.kpi.editor.client.fileio;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class DocumentWriter extends AbstractFileHandler<Path> {
    private final TextFile file;

    public DocumentWriter(TextFile file) {
        this.file = file;
    }

    @Override
    protected void checkPath(Path path) throws IOException {
        Path dir = path.toAbsolutePath().getParent();
        if (dir == null || !Files.isDirectory(dir) || !Files.isWritable(dir)) {
            throw new IOException("Немає доступу до папки " + dir);
        }
        if (Files.exists(path) && !Files.isWritable(path)) {
            throw new IOException("Файл доступний лише для читання");
        }
    }

    @Override
    protected Path process(Path path) throws IOException {
        TextEncoding encoding = file.encoding();
        String text = file.text().replace("\n", file.lineSeparator());

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        if (encoding.withBom()) {
            Bom.forCharset(encoding.charset()).ifPresent(bom -> out.writeBytes(bom.bytes()));
        }
        out.writeBytes(text.getBytes(encoding.charset()));

        // Спочатку тимчасовий файл, щоб не зіпсувати оригінал при збої
        Path temp = Files.createTempFile(path.toAbsolutePath().getParent(), ".save", ".tmp");
        try {
            Files.write(temp, out.toByteArray());
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } finally {
            Files.deleteIfExists(temp);
        }
        return path;
    }

    @Override
    protected String operationName() {
        return "Помилка запису";
    }
}
