package com.companybot.api;

import com.companybot.api.dto.PerfilRequest;
import com.companybot.dto.UsuarioPerfil;
import com.companybot.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Perfil do usuário autenticado por Bearer token. */
@RestController
@RequestMapping("/api/v1/perfil")
@Tag(name = "Perfil", description = "Dados do usuário autenticado")
@SecurityRequirement(name = "bearer-jwt")
public class PerfilApiController {

    private final UsuarioService usuarioService;

    public PerfilApiController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @Operation(summary = "Consulta o perfil do usuário do token")
    @GetMapping
    public UsuarioPerfil perfil(Authentication autenticacao) {
        return usuarioService.byDeslogin(autenticacao.getName())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "perfil do usuário '" + autenticacao.getName() + "'"));
    }

    @Operation(summary = "Atualiza dados do perfil (campos vazios mantêm o valor atual)")
    @PutMapping
    public UsuarioPerfil atualizar(@Valid @RequestBody PerfilRequest requisicao,
                                   Authentication autenticacao) {
        usuarioService.atualizarPerfil(autenticacao.getName(), requisicao.desperson(),
                requisicao.nrddd(), requisicao.nrphone(), requisicao.dtbirth());
        return usuarioService.byDeslogin(autenticacao.getName())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "perfil do usuário '" + autenticacao.getName() + "'"));
    }
}
