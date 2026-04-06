package com.library.exception;

public class BadRequestException extends RuntimeException {

    private Integer code = 400;

    public BadRequestException(String message) {
        super(message);
    }

    public BadRequestException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }
}
