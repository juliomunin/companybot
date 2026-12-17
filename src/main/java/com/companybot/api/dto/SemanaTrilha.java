package com.companybot.api.dto;

import com.companybot.dto.Aula;

import java.util.List;

/** Uma semana dentro de uma trilha de estudos. */
public record SemanaTrilha(
    int semana,
    String slug,
    String titulo,
    String resumo,
    String nivel,
    String icone,
    Integer duracaoMinutos,
    String duracaoFormatada,
    List<String> tags,
    String aulaUrl,
    String materialUrl
) {

    public static SemanaTrilha de(Aula aula) {
        return new SemanaTrilha(
            aula.semana(),
            aula.slug(),
            aula.titulo(),
            aula.resumo(),
            aula.nivel(),
            aula.icone(),
            aula.duracaoMinutos(),
            aula.duracaoFormatada(),
            aula.tags(),
            "/aulas/" + aula.slug(),
            aula.materialUrl()
        );
    }
}
