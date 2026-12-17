package com.companybot.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Erros da API no formato RFC 9457 (application/problem+json).
 * Fica restrito aos controllers do pacote {@code com.companybot.api} para
 * não interferir nas páginas HTML (ver GlobalExceptionHandler).
 */
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(basePackages = "com.companybot.api")
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail tratarValidacao(MethodArgumentNotValidException excecao) {
        ProblemDetail problema = problema(HttpStatus.BAD_REQUEST, "Requisição inválida",
                "Um ou mais campos estão inválidos.");
        Map<String, String> erros = new LinkedHashMap<>();
        for (FieldError erro : excecao.getBindingResult().getFieldErrors()) {
            erros.putIfAbsent(erro.getField(), erro.getDefaultMessage());
        }
        problema.setProperty("errors", erros);
        return problema;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail tratarCorpoIlegivel(HttpMessageNotReadableException excecao) {
        return problema(HttpStatus.BAD_REQUEST, "Requisição inválida",
                "Envie um JSON válido com os campos esperados.");
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail tratarCredenciais(BadCredentialsException excecao) {
        return problema(HttpStatus.UNAUTHORIZED, "Credenciais inválidas",
                "Usuário inexistente ou senha inválida.");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail tratarAcessoNegado(AccessDeniedException excecao) {
        return problema(HttpStatus.FORBIDDEN, "Acesso negado",
                "Sua conta não tem permissão para esta operação.");
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ProblemDetail tratarNaoEncontrado(RecursoNaoEncontradoException excecao) {
        return problema(HttpStatus.NOT_FOUND, "Não encontrado", excecao.getMessage());
    }

    @ExceptionHandler(ServicoIndisponivelException.class)
    public ProblemDetail tratarServicoIndisponivel(ServicoIndisponivelException excecao) {
        return problema(HttpStatus.SERVICE_UNAVAILABLE, "Serviço indisponível", excecao.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail tratarRegraDeNegocio(IllegalArgumentException excecao) {
        return problema(HttpStatus.BAD_REQUEST, "Requisição inválida", excecao.getMessage());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ProblemDetail tratarArquivoGrande(MaxUploadSizeExceededException excecao) {
        return problema(HttpStatus.PAYLOAD_TOO_LARGE, "Arquivo muito grande",
                "O limite para upload é de 10 MB.");
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail tratarErro(Exception excecao) {
        log.error("Erro não tratado na API", excecao);
        return problema(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno",
                "Não foi possível concluir a operação. Tente novamente em instantes.");
    }

    private ProblemDetail problema(HttpStatus status, String titulo, String detalhe) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, detalhe);
        problema.setTitle(titulo);
        return problema;
    }
}
