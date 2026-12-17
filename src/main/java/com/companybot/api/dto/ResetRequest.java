package com.companybot.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Redefinição de senha com o token recebido por e-mail (POST /api/v1/auth/reset). */
public record ResetRequest(
    @NotBlank(message = "Informe o token.")
    String token,

    @NotBlank(message = "Informe a nova senha.")
    @Size(min = 6, max = 20, message = "A senha deve ter entre 6 e 20 caracteres.")
    String despassword,

    @NotBlank(message = "Confirme a nova senha.")
    String despassword2
) {
}
