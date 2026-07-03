package com.io.stud.studio.common.exception;

public class InternalErrorException extends CustomException {

    public InternalErrorException() {
        super(ErrorCode.INTERNAL_ERROR);
    }

    public InternalErrorException(String message) {
        super(ErrorCode.INTERNAL_ERROR, message);
    }
}
