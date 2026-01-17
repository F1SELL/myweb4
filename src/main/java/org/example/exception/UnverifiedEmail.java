package org.example.exception;

import jakarta.ejb.ApplicationException;

@ApplicationException(rollback = false)
public class UnverifiedEmail extends BusinessException {

    private static String ERROR_CODE="UNVERIFIED_EMAIL";
    private static String ERROR_MESSAGE="Не подтвержденный email";

    public UnverifiedEmail(String message) {
        super(message, ERROR_CODE, ERROR_MESSAGE);
    }



}
