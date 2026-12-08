package ua.kpi.editor.client.remote;

import java.util.List;

public record Macro(Long id, String name, List<MacroStep> steps) {
}
