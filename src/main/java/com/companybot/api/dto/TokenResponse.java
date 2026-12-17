package com.companybot.api.dto;

/** Token emitido no login da API. */
public record TokenResponse(
    String accessToken,
    String tokenType,
    long expiresIn
) {
}
