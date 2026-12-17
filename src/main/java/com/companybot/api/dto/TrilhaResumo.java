package com.companybot.api.dto;

/** Visão geral de uma trilha disponível na API. */
public record TrilhaResumo(
    String categoria,
    int totalSemanas,
    String url
) {
}
