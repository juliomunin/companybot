package com.companybot.api.dto;

import jakarta.validation.constraints.NotBlank;

/** Credenciais enviadas em POST /api/v1/auth/login. */
public record LoginRequest(
    @NotBlank(message = "Informe o e-mail.")
    String deslogin,

    @NotBlank(message = "Informe a senha.")
    String despassword
) {
}
