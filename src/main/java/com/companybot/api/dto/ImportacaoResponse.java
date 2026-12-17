package com.companybot.api.dto;

/** Resultado da importação do CSV de IPTU (POST /api/v1/upload). */
public record ImportacaoResponse(int inseridos, int ignoradas) {
}
