package com.companybot.service;

import com.companybot.config.ResetProperties;
import com.companybot.config.SiteProperties;
import com.companybot.entity.Usuario;
import com.companybot.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;

/**
 * Gera e valida tokens de redefinição de senha sem persistir estado.
 * O token é assinado com HMAC-SHA256 e carrega o e-mail, a validade e uma
 * impressão digital do hash de senha atual. Como o hash muda a cada troca de
 * senha, o mesmo link deixa de funcionar imediatamente após o primeiro uso.
 */
@Service
public class PasswordResetService {

    private static final Logger log = LoggerFactory.getLogger(PasswordResetService.class);

    private final SiteProperties siteProperties;
    private final byte[] secret;
    private final Duration validade;
    private final Clock clock;
    private final Function<String, Optional<String>> hashAtual;

    @Autowired
    public PasswordResetService(ResetProperties properties, SiteProperties siteProperties,
                                UsuarioRepository usuarioRepository) {
        this(properties, siteProperties, Clock.systemUTC(),
                email -> usuarioRepository.findLatestByDeslogin(email).map(Usuario::getDespassword));
    }

    PasswordResetService(ResetProperties properties, SiteProperties siteProperties, Clock clock) {
        this(properties, siteProperties, clock, email -> Optional.of(""));
    }

    PasswordResetService(ResetProperties properties, SiteProperties siteProperties, Clock clock,
                         Function<String, Optional<String>> hashAtual) {
        this.siteProperties = siteProperties;
        this.clock = clock;
        this.validade = Duration.ofMinutes(properties.expirationMinutesOuPadrao());
        this.secret = segredo(properties.secret());
        this.hashAtual = hashAtual;
    }

    public String gerarToken(String email) {
        String normalizado = normalizar(email);
        if (normalizado == null) {
            throw new IllegalArgumentException("Informe um e-mail válido para redefinir a senha.");
        }
        String hash = hashAtual.apply(normalizado)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado!"));
        long expiraEm = clock.instant().plus(validade).getEpochSecond();
        String payload = normalizado + "|" + expiraEm + "|" + impressaoDigital(hash);
        String conteudo = payload + "|" + assinar(payload);
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(conteudo.getBytes(StandardCharsets.UTF_8));
    }

    public Optional<String> validarToken(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        try {
            String conteudo = new String(Base64.getUrlDecoder().decode(token.trim()),
                    StandardCharsets.UTF_8);
            int ultimo = conteudo.lastIndexOf('|');
            int penultimo = conteudo.lastIndexOf('|', ultimo - 1);
            int antepenultimo = conteudo.lastIndexOf('|', penultimo - 1);
            if (antepenultimo <= 0 || penultimo <= antepenultimo || ultimo <= penultimo) {
                return Optional.empty();
            }

            String email = conteudo.substring(0, antepenultimo);
            String expiraEmTexto = conteudo.substring(antepenultimo + 1, penultimo);
            String impressao = conteudo.substring(penultimo + 1, ultimo);
            String assinatura = conteudo.substring(ultimo + 1);
            long expiraEm = Long.parseLong(expiraEmTexto);

            String esperada = assinar(email + "|" + expiraEmTexto + "|" + impressao);
            if (!MessageDigest.isEqual(esperada.getBytes(StandardCharsets.UTF_8),
                    assinatura.getBytes(StandardCharsets.UTF_8))) {
                return Optional.empty();
            }
            if (clock.instant().getEpochSecond() > expiraEm) {
                return Optional.empty();
            }
            // Senha alterada (inclusive pelo próprio token) invalida o link.
            String atual = impressaoDigital(hashAtual.apply(email).orElse(null));
            if (!MessageDigest.isEqual(atual.getBytes(StandardCharsets.UTF_8),
                    impressao.getBytes(StandardCharsets.UTF_8))) {
                return Optional.empty();
            }
            return Optional.of(email);
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    public String link(String token) {
        return siteProperties.urlOuPadrao() + "/reset?token=" + token;
    }

    public int validadeEmMinutos() {
        return (int) validade.toMinutes();
    }

    private String normalizar(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String impressaoDigital(String hash) {
        try {
            byte[] resumo = MessageDigest.getInstance("SHA-256")
                    .digest((hash == null ? "" : hash).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(resumo).substring(0, 16);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Falha ao derivar impressão da senha.", e);
        }
    }

    private String assinar(String payload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Falha ao assinar token de redefinição de senha.", e);
        }
    }

    private byte[] segredo(String configurado) {
        if (configurado != null && !configurado.isBlank()) {
            return configurado.getBytes(StandardCharsets.UTF_8);
        }
        byte[] aleatorio = new byte[32];
        new SecureRandom().nextBytes(aleatorio);
        log.error("RESET_SECRET não configurado: os links de redefinição serão invalidados a cada "
                + "reinício e não funcionam entre instâncias. Defina RESET_SECRET no ambiente.");
        return aleatorio;
    }
}
