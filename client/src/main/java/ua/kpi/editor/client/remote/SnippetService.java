package ua.kpi.editor.client.remote;

import com.fasterxml.jackson.core.type.TypeReference;
import java.util.List;

public class SnippetService {
    private static final String PATH = "/api/snippets";

    private final ServiceClient client;

    public SnippetService(ServiceClient client) {
        this.client = client;
    }

    public List<Snippet> findAll() throws ServiceException {
        return client.get(PATH, new TypeReference<>() { });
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
