package com.koraxdd.requestlab.common.exception;

import org.springframework.http.HttpStatus;

public class RequestExecutionException extends RuntimeException {
    private final HttpStatus status;

    public RequestExecutionException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
