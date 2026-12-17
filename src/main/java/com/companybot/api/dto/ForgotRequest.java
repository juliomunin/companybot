package com.companybot.api.dto;

import jakarta.validation.constraints.NotBlank;

/** Pedido de recuperação de senha (POST /api/v1/auth/forgot). */
public record ForgotRequest(
    @NotBlank(message = "Informe o e-mail.")
    String deslogin
) {
}
