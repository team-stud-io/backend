package com.io.stud.studio.common.exception;

public class ConflictException extends CustomException {

    public ConflictException() {
        super(ErrorCode.CONFLICT);
    }

    public ConflictException(String message) {
        super(ErrorCode.CONFLICT, message);
    }

    public ConflictException(String message, String field) {
        super(ErrorCode.CONFLICT, message, field);
    }
}
