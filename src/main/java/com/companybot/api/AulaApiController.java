package com.companybot.api;

import com.companybot.api.dto.AulaResumo;
import com.companybot.dto.Aula;
import com.companybot.service.AulaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Acervo de aulas exposto em JSON. */
@RestController
@RequestMapping("/api/v1/aulas")
@Tag(name = "Aulas", description = "Consultas ao acervo de aulas e dicas")
public class AulaApiController {

    private final AulaService aulaService;

    public AulaApiController(AulaService aulaService) {
        this.aulaService = aulaService;
    }

    @Operation(summary = "Lista as aulas, opcionalmente filtrando por categoria e busca")
    @GetMapping
    public List<AulaResumo> listar(
            @Parameter(description = "Categoria exata, por exemplo Java")
            @RequestParam(required = false) String categoria,
            @Parameter(description = "Termo livre (título, resumo, categoria ou tags)")
            @RequestParam(required = false) String busca) {
        return aulaService.listar(categoria, busca).stream()
                .map(AulaResumo::de)
                .toList();
    }

    @Operation(summary = "Detalha uma aula pelo slug, incluindo as seções")
    @GetMapping("/{slug}")
    public Aula detalhe(@PathVariable String slug) {
        return aulaService.porSlug(slug)
                .orElseThrow(() -> new RecursoNaoEncontradoException("aula '" + slug + "'"));
    }
}
