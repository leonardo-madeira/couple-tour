package com.gableo.coupletour.exception;

import org.springframework.http.HttpStatus;

public class CredenciaisInvalidasException extends ApiException {

    public CredenciaisInvalidasException(String mensagem) {
        super(HttpStatus.UNAUTHORIZED, mensagem);
    }
}
