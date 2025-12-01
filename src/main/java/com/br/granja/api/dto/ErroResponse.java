package com.br.granja.api.dto;

import java.time.LocalDateTime;

public class ErroResponse {

    private final String codigo;
    private final String mensagem;
    private final LocalDateTime timestamp;

    public ErroResponse(String codigo, String mensagem) {
        this.codigo = codigo;
        this.mensagem = mensagem;
        this.timestamp = LocalDateTime.now();
    }

    public String getCodigo() {
        return codigo;
    }

    public String getMensagem() {
        return mensagem;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}

