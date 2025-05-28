package com.venturasecurities.easeapi.http.exception;

public class AuthTokenException extends EaseApiException {
    public AuthTokenException(String message, int code) {
        super(message, code);
    }
}
