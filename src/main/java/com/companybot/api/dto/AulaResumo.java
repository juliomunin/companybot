package com.companybot.api.dto;

import com.companybot.dto.Aula;

import java.time.LocalDate;
import java.util.List;

/** Versão enxuta da aula para a listagem da API (sem o conteúdo das seções). */
public record AulaResumo(
    String slug,
    String titulo,
    String resumo,
    String categoria,
    String nivel,
    String icone,
    Integer duracaoMinutos,
    String duracaoFormatada,
    LocalDate data,
    Boolean destaque,
    Integer semana,
    List<String> tags
) {

    public static AulaResumo de(Aula aula) {
        return new AulaResumo(
            aula.slug(),
            aula.titulo(),
            aula.resumo(),
            aula.categoria(),
            aula.nivel(),
            aula.icone(),
            aula.duracaoMinutos(),
            aula.duracaoFormatada(),
            aula.data(),
            aula.destaque(),
            aula.semana(),
            aula.tags()
        );
    }
}
