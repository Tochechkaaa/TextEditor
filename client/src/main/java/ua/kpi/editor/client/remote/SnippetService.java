package ua.kpi.editor.client.remote;

import com.fasterxml.jackson.core.type.TypeReference;
import java.util.List;

public class SnippetService {
    private static final String PATH = "/api/snippets";
    private static final String CACHE_NAME = "snippets";
    private static final TypeReference<List<Snippet>> LIST_TYPE = new TypeReference<>() { };

    private final ServiceClient client;
    private final LocalCache cache;
    private boolean offline;

    public SnippetService(ServiceClient client, LocalCache cache) {
        this.client = client;
        this.cache = cache;
    }

    // Без сервісу повертає кешовану копію, щоб сніппети працювали офлайн
    public List<Snippet> findAll() {
        try {
            List<Snippet> snippets = client.get(PATH, LIST_TYPE);
            cache.save(CACHE_NAME, snippets);
            offline = false;
            return snippets;
        } catch (ServiceException e) {
            offline = true;
            return cache.load(CACHE_NAME, LIST_TYPE).orElse(List.of());
        }
    }

    public boolean isOffline() {
        return offline;
    }

    public Snippet create(Snippet snippet) throws ServiceException {
        return client.post(PATH, snippet, new TypeReference<>() { });
    }

    public Snippet update(Snippet snippet) throws ServiceException {
        return client.put(PATH + "/" + snippet.id(), snippet, new TypeReference<>() { });
    }

    public void delete(long id) throws ServiceException {
        client.delete(PATH + "/" + id);
    }
}
