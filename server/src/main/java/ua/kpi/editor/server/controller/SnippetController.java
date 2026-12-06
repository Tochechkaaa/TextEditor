package ua.kpi.editor.server.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import ua.kpi.editor.server.model.Snippet;
import ua.kpi.editor.server.repository.SnippetRepository;

@RestController
@RequestMapping("/api/snippets")
public class SnippetController {
    private final SnippetRepository repository;

    public SnippetController(SnippetRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Snippet> findAll() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Snippet findById(@PathVariable long id) {
        return repository.findById(id).orElseThrow(() -> notFound(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Snippet create(@Valid @RequestBody Snippet snippet) {
        return repository.insert(snippet);
    }

    @PutMapping("/{id}")
    public Snippet update(@PathVariable long id, @Valid @RequestBody Snippet snippet) {
        if (!repository.update(id, snippet)) {
            throw notFound(id);
        }
        return new Snippet(id, snippet.trigger(), snippet.body(), snippet.language());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        if (!repository.delete(id)) {
            throw notFound(id);
        }
    }

    private static ResponseStatusException notFound(long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Сніппет " + id + " не знайдено");
    }
}
