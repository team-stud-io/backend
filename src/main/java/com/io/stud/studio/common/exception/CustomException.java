package com.io.stud.studio.common.exception;

import lombok.Getter;

@Getter
public class CustomException extends RuntimeException {

    private final ErrorCode errorCode;
    private final String field;

    public CustomException(ErrorCode errorCode) {
        this(errorCode, errorCode.getMessage(), null);
    }

    public CustomException(ErrorCode errorCode, String message) {
        this(errorCode, message, null);
    }

    public CustomException(ErrorCode errorCode, String message, String field) {
        super(message);
        this.errorCode = errorCode;
        this.field = field;
    }

    public static CustomException invalidRequest(String message) {
        return new CustomException(ErrorCode.INVALID_REQUEST, message);
    }

    public static CustomException invalidRequest(String message, String field) {
        return new CustomException(ErrorCode.INVALID_REQUEST, message, field);
    }

    public static CustomException unauthorized(String message) {
        return new CustomException(ErrorCode.UNAUTHORIZED, message);
    }

    public static CustomException forbidden(String message) {
        return new CustomException(ErrorCode.FORBIDDEN, message);
    }

    public static CustomException notFound(String message) {
        return new CustomException(ErrorCode.NOT_FOUND, message);
    }

    public static CustomException conflict(String message) {
        return new CustomException(ErrorCode.CONFLICT, message);
    }

    public static CustomException conflict(String message, String field) {
        return new CustomException(ErrorCode.CONFLICT, message, field);
    }

    public static CustomException fileTooLarge(String message) {
        return new CustomException(ErrorCode.FILE_TOO_LARGE, message);
    }

    public static CustomException unsupportedFileType(String message) {
        return new CustomException(ErrorCode.UNSUPPORTED_FILE_TYPE, message);
    }

    public static CustomException internalError(String message) {
        return new CustomException(ErrorCode.INTERNAL_ERROR, message);
    }
}
