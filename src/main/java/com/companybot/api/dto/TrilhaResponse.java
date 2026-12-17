package com.companybot.api.dto;

import java.util.List;

/** Trilha completa de uma categoria, com as semanas em ordem. */
public record TrilhaResponse(
    String categoria,
    int totalSemanas,
    List<SemanaTrilha> semanas
) {
}
