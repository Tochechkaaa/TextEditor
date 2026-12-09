package ua.kpi.editor.client.remote;

import com.fasterxml.jackson.core.type.TypeReference;

public class SettingsService {
    private static final String PATH = "/api/settings";
    private static final String CACHE_NAME = "settings";
    private static final TypeReference<EditorSettings> TYPE = new TypeReference<>() { };

    private final ServiceClient client;
    private final LocalCache cache;

    public SettingsService(ServiceClient client, LocalCache cache) {
        this.client = client;
        this.cache = cache;
    }

    public EditorSettings load() {
        try {
            EditorSettings settings = client.get(PATH, TYPE);
            cache.save(CACHE_NAME, settings);
            return settings;
        } catch (ServiceException e) {
            return cache.load(CACHE_NAME, TYPE).orElse(EditorSettings.DEFAULT);
        }
    }

    // Локальна копія оновлюється навіть без сервісу
    public void save(EditorSettings settings) throws ServiceException {
        cache.save(CACHE_NAME, settings);
        client.put(PATH, settings, TYPE);
    }
}
