package com.companybot.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Mensagem do formulário de contato (POST /api/v1/contato). */
public record ContatoRequest(
    @NotBlank(message = "Informe o nome.")
    @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres.")
    String name,

    @Size(max = 20, message = "O telefone deve ter no máximo 20 caracteres.")
    String phone,

    @NotBlank(message = "Informe o e-mail.")
    @Email(message = "Informe um e-mail em formato válido.")
    @Size(max = 160, message = "O e-mail deve ter no máximo 160 caracteres.")
    String email,

    @NotBlank(message = "Escreva a mensagem.")
    @Size(max = 4000, message = "A mensagem deve ter no máximo 4000 caracteres.")
    String message
) {
}
