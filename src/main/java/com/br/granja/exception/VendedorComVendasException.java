package com.br.granja.exception;

import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.http.HttpStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class VendedorComVendasException extends RuntimeException {
    public VendedorComVendasException(String mensagem) {
        super(mensagem);
    }
}

