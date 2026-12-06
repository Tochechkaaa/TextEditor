package ua.kpi.editor.server.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import ua.kpi.editor.server.model.Macro;
import ua.kpi.editor.server.repository.MacroRepository;

@RestController
@RequestMapping("/api/macros")
public class MacroController {
    private final MacroRepository repository;

    public MacroController(MacroRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Macro> findAll() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Macro findById(@PathVariable long id) {
        return repository.findById(id).orElseThrow(() -> notFound(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Macro create(@Valid @RequestBody Macro macro) {
        return repository.insert(macro);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        if (!repository.delete(id)) {
            throw notFound(id);
        }
    }

    private static ResponseStatusException notFound(long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Макрос " + id + " не знайдено");
    }
}
