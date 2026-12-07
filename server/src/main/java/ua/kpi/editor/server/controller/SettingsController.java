package ua.kpi.editor.server.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ua.kpi.editor.server.model.EditorSettings;
import ua.kpi.editor.server.repository.SettingsRepository;

@RestController
@RequestMapping("/api/settings")
public class SettingsController {
    private final SettingsRepository repository;

    public SettingsController(SettingsRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public EditorSettings get() {
        return repository.load();
    }

    @PutMapping
    public EditorSettings update(@Valid @RequestBody EditorSettings settings) {
        repository.save(settings);
        return settings;
    }
}
