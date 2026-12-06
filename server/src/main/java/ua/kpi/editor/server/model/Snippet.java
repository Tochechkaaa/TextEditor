package ua.kpi.editor.server.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record Snippet(
        Long id,
        @NotBlank @Size(max = 50) String trigger,
        @NotBlank String body,
        @NotBlank @Size(max = 20) String language) {
}
