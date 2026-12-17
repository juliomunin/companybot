package com.companybot.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Dados de cadastro enviados em POST /api/v1/auth/registrar. */
public record RegistroRequest(
    @NotBlank(message = "Informe o nome.")
    @Size(max = 80, message = "O nome deve ter no máximo 80 caracteres.")
    String nome,

    @Size(max = 80, message = "O sobrenome deve ter no máximo 80 caracteres.")
    String sobrenome,

    @NotBlank(message = "Informe o e-mail.")
    @Email(message = "Informe um e-mail em formato válido.")
    @Size(max = 160, message = "O e-mail deve ter no máximo 160 caracteres.")
    String deslogin,

    @NotBlank(message = "Informe a senha.")
    @Size(min = 6, max = 20, message = "A senha deve ter entre 6 e 20 caracteres.")
    String despassword
) {
}
