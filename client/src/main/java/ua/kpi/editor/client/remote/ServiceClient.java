package ua.kpi.editor.client.remote;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

// Тонка обгортка над HttpClient для REST-сервісу редактора
public class ServiceClient {
    private static final Duration TIMEOUT = Duration.ofSeconds(3);

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
    private final ObjectMapper json = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    private final String baseUrl;

    public ServiceClient() {
        this(System.getProperty("editor.service.url", "http://localhost:8000"));
    }

    public ServiceClient(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public boolean isAvailable() {
        try {
            return send(request("/health").GET()).statusCode() == 200;
        } catch (ServiceException e) {
            return false;
        }
    }

    public <T> T get(String path, TypeReference<T> type) throws ServiceException {
        return read(send(request(path).GET()), type);
    }

    public <T> T post(String path, Object body, TypeReference<T> type) throws ServiceException {
        return read(send(request(path).POST(jsonBody(body))), type);
    }

    public <T> T put(String path, Object body, TypeReference<T> type) throws ServiceException {
        return read(send(request(path).PUT(jsonBody(body))), type);
    }

    public void delete(String path) throws ServiceException {
        check(send(request(path).DELETE()));
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(TIMEOUT)
                .header("Content-Type", "application/json");
    }

    private HttpRequest.BodyPublisher jsonBody(Object body) throws ServiceException {
        try {
            return HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body));
        } catch (IOException e) {
            throw new ServiceException("Не вдалося підготувати запит", e);
        }
    }

    private HttpResponse<String> send(HttpRequest.Builder builder) throws ServiceException {
        try {
            return http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new ServiceException("Сервіс недоступний", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServiceException("Запит перервано", e);
        }
    }

    private <T> T read(HttpResponse<String> response, TypeReference<T> type) throws ServiceException {
        check(response);
        try {
            return json.readValue(response.body(), type);
        } catch (IOException e) {
            throw new ServiceException("Некоректна відповідь сервісу", e);
        }
    }

    private void check(HttpResponse<String> response) throws ServiceException {
        if (response.statusCode() >= 400) {
            throw new ServiceException("Сервіс повернув " + response.statusCode() + ": " + response.body());
        }
    }
}
