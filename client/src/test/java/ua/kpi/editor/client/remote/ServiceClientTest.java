package ua.kpi.editor.client.remote;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.core.type.TypeReference;
import java.io.IOException;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class ServiceClientTest {
    private static final TypeReference<Map<String, Object>> MAP = new TypeReference<>() { };

    private final FakeService service = new FakeService();
    private final ServiceClient client = new ServiceClient(service.url());

    ServiceClientTest() throws IOException {
    }

    @AfterEach
    void stop() {
        service.close();
    }

    @Test
    void availableOnlyWhenHealthAnswers() {
        assertFalse(client.isAvailable());
        service.respond("GET /health", 200, "{\"status\":\"ok\"}");
        assertTrue(client.isAvailable());
        assertFalse(new ServiceClient("http://127.0.0.1:1").isAvailable());
    }

    @Test
    void sendsJsonAndReadsJson() throws ServiceException {
        service.respond("POST /api/x", 201, "{\"id\":7}")
                .respond("PUT /api/x/7", 200, "{\"id\":7,\"extra\":true}")
                .respond("GET /api/x/7", 200, "{\"id\":7}")
                .respond("DELETE /api/x/7", 204, "");

        assertEquals(7, client.post("/api/x", Map.of("name", "a"), MAP).get("id"));
        assertEquals(true, client.put("/api/x/7", Map.of("name", "b"), MAP).get("extra"));
        assertEquals(7, client.get("/api/x/7", MAP).get("id"));
        client.delete("/api/x/7");

        assertEquals("POST /api/x {\"name\":\"a\"}", service.requests().get(0));
        assertEquals("DELETE /api/x/7", service.requests().get(3));
    }

    @Test
    void errorStatusBecomesServiceException() {
        service.respond("GET /api/x", 409, "{\"error\":\"Такий запис уже існує\"}");
        ServiceException e = assertThrows(ServiceException.class, () -> client.get("/api/x", MAP));
        assertTrue(e.getMessage().contains("409"));
        assertThrows(ServiceException.class, () -> client.delete("/api/missing"));
    }

    @Test
    void brokenAnswerOrUnserializableBodyIsReported() {
        service.respond("GET /api/x", 200, "not json");
        assertEquals("Некоректна відповідь сервісу",
                assertThrows(ServiceException.class, () -> client.get("/api/x", MAP)).getMessage());
        assertEquals("Не вдалося підготувати запит",
                assertThrows(ServiceException.class, () -> client.post("/api/x", new Object(), MAP)).getMessage());
    }

    @Test
    void defaultUrlComesFromSystemProperty() {
        System.setProperty("editor.service.url", service.url());
        try {
            service.respond("GET /health", 200, "{}");
            assertTrue(new ServiceClient().isAvailable());
        } finally {
            System.clearProperty("editor.service.url");
        }
    }

    @Test
    void interruptedRequestKeepsInterruptFlag() {
        service.respond("GET /api/x", 200, "{}");
        Thread.currentThread().interrupt();
        try {
            ServiceException e = assertThrows(ServiceException.class, () -> client.get("/api/x", MAP));
            assertEquals("Запит перервано", e.getMessage());
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }
}
