package ua.kpi.editor.client.remote;

import com.fasterxml.jackson.core.type.TypeReference;
import java.util.List;
import ua.kpi.editor.client.editing.RecordedEdit;

public class MacroService {
    private static final String PATH = "/api/macros";
    private static final String CACHE_NAME = "macros";
    private static final TypeReference<List<Macro>> LIST_TYPE = new TypeReference<>() { };

    private final ServiceClient client;
    private final LocalCache cache;

    public MacroService(ServiceClient client, LocalCache cache) {
        this.client = client;
        this.cache = cache;
    }

    public List<Macro> findAll() {
        try {
            List<Macro> macros = client.get(PATH, LIST_TYPE);
            cache.save(CACHE_NAME, macros);
            return macros;
        } catch (ServiceException e) {
            return cache.load(CACHE_NAME, LIST_TYPE).orElse(List.of());
        }
    }

    public Macro save(String name, List<RecordedEdit> edits) throws ServiceException {
        List<MacroStep> steps = edits.stream()
                .map(edit -> new MacroStep(edit.type().name(), edit.start(), edit.end(), edit.text()))
                .toList();
        return client.post(PATH, new Macro(null, name, steps), new TypeReference<>() { });
    }

    public void delete(long id) throws ServiceException {
        client.delete(PATH + "/" + id);
    }

    public static List<RecordedEdit> toEdits(Macro macro) {
        return macro.steps().stream()
                .map(step -> new RecordedEdit(RecordedEdit.Type.valueOf(step.type()), step.start(), step.end(),
                        step.text() == null ? "" : step.text()))
                .toList();
    }
}
