package com.io.stud.studio.common.exception;

public class FileTooLargeException extends CustomException {

    public FileTooLargeException() {
        super(ErrorCode.FILE_TOO_LARGE);
    }

    public FileTooLargeException(String message) {
        super(ErrorCode.FILE_TOO_LARGE, message);
    }
}
