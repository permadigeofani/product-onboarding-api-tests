package com.permadigeofani.onboarding.server;

/** An error that the API returns to the caller. */
class ApiException extends RuntimeException {
    final int httpStatus;
    final String field;

    ApiException(int httpStatus, String message, String field) {
        super(message);
        this.httpStatus = httpStatus;
        this.field = field;
    }

    ApiException(int httpStatus, String message) {
        this(httpStatus, message, null);
    }
}
