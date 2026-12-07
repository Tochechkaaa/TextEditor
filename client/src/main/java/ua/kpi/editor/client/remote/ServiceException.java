package ua.kpi.editor.client.remote;

import java.io.IOException;

public class ServiceException extends IOException {

    public ServiceException(String message) {
        super(message);
    }

    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
