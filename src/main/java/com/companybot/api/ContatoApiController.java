package com.companybot.api;

import com.companybot.api.dto.ContatoRequest;
import com.companybot.api.dto.MensagemResponse;
import com.companybot.service.MailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Envio de mensagens do formulário de contato via API. */
@RestController
@RequestMapping("/api/v1/contato")
@Tag(name = "Contato", description = "Mensagens para a equipe")
public class ContatoApiController {

    private final MailService mailService;

    public ContatoApiController(MailService mailService) {
        this.mailService = mailService;
    }

    @Operation(summary = "Envia uma mensagem para a equipe")
    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public MensagemResponse enviar(@Valid @RequestBody ContatoRequest requisicao) {
        boolean enviado = mailService.enviarContato(
                requisicao.name().trim(),
                requisicao.email().trim(),
                requisicao.phone() == null ? "" : requisicao.phone().trim(),
                requisicao.message().trim());
        if (!enviado) {
            throw new ServicoIndisponivelException(
                    "Não foi possível enviar sua mensagem agora. Tente novamente em instantes.");
        }
        return new MensagemResponse("Mensagem enviada com sucesso. Obrigado pelo contato!");
    }
}
