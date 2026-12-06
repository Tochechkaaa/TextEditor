package ua.kpi.editor.server.model;

import java.util.List;

public record Macro(Long id, String name, List<MacroStep> steps) {
}
