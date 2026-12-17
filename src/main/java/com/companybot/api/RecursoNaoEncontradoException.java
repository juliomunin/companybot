package com.companybot.api;

/** Recurso pedido pela API que não existe (vira 404 em JSON). */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String recurso) {
        super("Recurso não encontrado: " + recurso);
    }
}
