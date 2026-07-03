package com.io.stud.studio.common.exception;

public class InvalidRequestException extends CustomException {

    public InvalidRequestException() {
        super(ErrorCode.INVALID_REQUEST);
    }

    public InvalidRequestException(String message) {
        super(ErrorCode.INVALID_REQUEST, message);
    }

    public InvalidRequestException(String message, String field) {
        super(ErrorCode.INVALID_REQUEST, message, field);
    }
}
