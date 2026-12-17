package com.companybot.api;

import com.companybot.api.dto.ImportacaoResponse;
import com.companybot.service.IptuSpImportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/** Importação do CSV de IPTU (SP) via API, restrita a administradores. */
@RestController
@RequestMapping("/api/v1/upload")
@Tag(name = "Upload", description = "Importação do CSV de IPTU")
@SecurityRequirement(name = "bearer-jwt")
public class UploadApiController {

    private final IptuSpImportService iptuSpImportService;

    public UploadApiController(IptuSpImportService iptuSpImportService) {
        this.iptuSpImportService = iptuSpImportService;
    }

    @Operation(summary = "Importa um CSV de IPTU separado por ';' (requer ADMIN)")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImportacaoResponse importar(@RequestParam("file") MultipartFile arquivo) {
        try {
            var resultado = iptuSpImportService.importar(arquivo);
            return new ImportacaoResponse(resultado.inseridos(), resultado.ignoradas());
        } catch (IOException e) {
            throw new IllegalArgumentException("Falha ao ler o arquivo enviado!");
        }
    }
}
