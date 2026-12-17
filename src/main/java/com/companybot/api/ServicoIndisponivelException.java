package com.companybot.api;

/** Dependência externa indisponível no momento (vira 503 em JSON). */
public class ServicoIndisponivelException extends RuntimeException {

    public ServicoIndisponivelException(String mensagem) {
        super(mensagem);
    }
}
