package com.companybot.api;

import com.companybot.api.dto.SemanaTrilha;
import com.companybot.api.dto.TrilhaResumo;
import com.companybot.api.dto.TrilhaResponse;
import com.companybot.dto.Aula;
import com.companybot.service.AulaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Trilhas de estudo numeradas (ex.: Java em 8 semanas). */
@RestController
@RequestMapping("/api/v1/trilhas")
@Tag(name = "Trilhas", description = "Trilhas de estudo com as semanas em ordem")
public class TrilhaApiController {

    private final AulaService aulaService;

    public TrilhaApiController(AulaService aulaService) {
        this.aulaService = aulaService;
    }

    @Operation(summary = "Lista as trilhas disponíveis")
    @GetMapping
    public List<TrilhaResumo> listar() {
        return aulaService.categorias().stream()
                .map(categoria -> {
                    int total = aulaService.trilha(categoria).size();
                    return total == 0 ? null
                            : new TrilhaResumo(categoria, total, "/api/v1/trilhas/" + categoria);
                })
                .filter(trilha -> trilha != null)
                .toList();
    }

    @Operation(summary = "Detalha uma trilha com as semanas em ordem")
    @GetMapping("/{categoria}")
    public TrilhaResponse porCategoria(@PathVariable String categoria) {
        List<Aula> semanas = aulaService.trilha(categoria);
        if (semanas.isEmpty()) {
            throw new RecursoNaoEncontradoException("trilha '" + categoria + "'");
        }
        return new TrilhaResponse(
                semanas.get(0).categoria(),
                semanas.size(),
                semanas.stream().map(SemanaTrilha::de).toList());
    }
}
