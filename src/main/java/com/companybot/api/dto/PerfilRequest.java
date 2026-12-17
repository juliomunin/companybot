package com.companybot.api.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Atualização do perfil autenticado (PUT /api/v1/perfil).
 * Campos nulos ou vazios preservam o valor atual.
 */
public record PerfilRequest(
    @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres.")
    String desperson,

    @Pattern(regexp = "^$|\\d{2}", message = "DDD deve ter exatamente 2 dígitos.")
    String nrddd,

    @Pattern(regexp = "^$|\\d{8,9}", message = "Telefone deve ter 8 ou 9 dígitos.")
    String nrphone,

    LocalDate dtbirth
) {
}
