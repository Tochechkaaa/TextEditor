package ua.kpi.editor.server.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record EditorSettings(
        @NotBlank String fontFamily,
        @Min(8) @Max(48) int fontSize,
        @Pattern(regexp = "light|dark") String theme,
        @Min(1) @Max(8) int tabSize) {

    public static final EditorSettings DEFAULT = new EditorSettings("Consolas", 14, "light", 4);
}
