package com.library.exception;

public class ResourceNotFoundException extends RuntimeException {

    private Integer code = 404;

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }
}
