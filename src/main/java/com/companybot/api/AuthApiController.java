package com.companybot.api;

import com.companybot.api.dto.ForgotRequest;
import com.companybot.api.dto.LoginRequest;
import com.companybot.api.dto.MensagemResponse;
import com.companybot.api.dto.RegistroRequest;
import com.companybot.api.dto.ResetRequest;
import com.companybot.api.dto.TokenResponse;
import com.companybot.service.JwtService;
import com.companybot.service.MailService;
import com.companybot.service.PasswordResetService;
import com.companybot.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Autenticação e recuperação de senha via API. */
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticação", description = "Login, cadastro e recuperação de senha")
public class AuthApiController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioService usuarioService;
    private final MailService mailService;
    private final PasswordResetService passwordResetService;

    public AuthApiController(AuthenticationManager authenticationManager,
                             JwtService jwtService,
                             UsuarioService usuarioService,
                             MailService mailService,
                             PasswordResetService passwordResetService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.usuarioService = usuarioService;
        this.mailService = mailService;
        this.passwordResetService = passwordResetService;
    }

    @Operation(summary = "Autentica e devolve um token JWT",
            description = "Use o token no cabeçalho Authorization: Bearer <token>.")
    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest requisicao) {
        Authentication autenticacao = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        requisicao.deslogin().trim(), requisicao.despassword()));
        return new TokenResponse(jwtService.gerar(autenticacao), "Bearer",
                jwtService.validadeEmSegundos());
    }

    @Operation(summary = "Cria uma conta de usuário")
    @PostMapping("/registrar")
    @ResponseStatus(HttpStatus.CREATED)
    public MensagemResponse registrar(@Valid @RequestBody RegistroRequest requisicao) {
        usuarioService.registrar(requisicao.nome(), requisicao.sobrenome(),
                requisicao.deslogin(), requisicao.despassword());
        return new MensagemResponse("Conta criada com sucesso. Faça login para obter um token.");
    }

    @Operation(summary = "Envia as instruções de recuperação de senha",
            description = "A resposta é sempre a mesma, exista ou não a conta.")
    @PostMapping("/forgot")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public MensagemResponse forgot(@Valid @RequestBody ForgotRequest requisicao) {
        usuarioService.pessoaPorDeslogin(requisicao.deslogin()).ifPresent(pessoa -> {
            String nome = pessoa.getDesperson() != null ? pessoa.getDesperson() : requisicao.deslogin();
            mailService.enviarRecuperacao(requisicao.deslogin(), nome);
        });
        return new MensagemResponse(
                "Se o e-mail estiver cadastrado, as instruções de recuperação serão enviadas.");
    }

    @Operation(summary = "Redefine a senha com o token recebido por e-mail")
    @PostMapping("/reset")
    public MensagemResponse reset(@Valid @RequestBody ResetRequest requisicao) {
        String email = passwordResetService.validarToken(requisicao.token())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Link de redefinição inválido ou expirado. Solicite um novo."));
        if (!requisicao.despassword().equals(requisicao.despassword2())) {
            throw new IllegalArgumentException("As senhas não conferem!");
        }
        usuarioService.alterarSenha(email, requisicao.despassword());
        return new MensagemResponse("Senha alterada com sucesso. Faça login com a nova senha.");
    }
}
