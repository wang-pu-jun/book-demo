package com.library.exception;

public class RateLimitException extends RuntimeException {

    private Integer code = 429;

    public RateLimitException(String message) {
        super(message);
    }

    public Integer getCode() {
        return code;
    }
}
