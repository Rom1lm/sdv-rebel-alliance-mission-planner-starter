package com.supdevinci.rebelalliancemissionplanner.exception;

import org.springframework.web.client.RestClientException;

public class SwapiIndisponibleException extends RuntimeException {
    public SwapiIndisponibleException(String message, RestClientException e) {
        super(message);
    }
}
