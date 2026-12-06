package ua.kpi.editor.server.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record Macro(
        Long id,
        @NotBlank String name,
        @NotEmpty List<@Valid MacroStep> steps) {
}
