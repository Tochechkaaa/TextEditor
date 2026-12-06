package ua.kpi.editor.server.model;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;

// Один записаний крок: INSERT, DELETE або REPLACE над діапазоном [start, end)
public record MacroStep(
        @Pattern(regexp = "INSERT|DELETE|REPLACE") String type,
        @PositiveOrZero int start,
        @PositiveOrZero int end,
        String text) {
}
