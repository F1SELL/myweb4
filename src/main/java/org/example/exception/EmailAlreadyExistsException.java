package org.example.exception;

import jakarta.ejb.ApplicationException;

@ApplicationException(rollback = false)
public class EmailAlreadyExistsException extends BusinessException {
    private static String ERROR_CODE="EMAIL_ALREADY_EXISTS";
    private static String ERROR_MESSAGE="Этот email уже используется";

    public EmailAlreadyExistsException(String message) {
        super(message, ERROR_CODE, ERROR_MESSAGE);
    }

}
