package com.io.stud.studio.common.exception;

public class UnsupportedFileTypeException extends CustomException {

    public UnsupportedFileTypeException() {
        super(ErrorCode.UNSUPPORTED_FILE_TYPE);
    }

    public UnsupportedFileTypeException(String message) {
        super(ErrorCode.UNSUPPORTED_FILE_TYPE, message);
    }
}
