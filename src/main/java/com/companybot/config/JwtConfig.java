package com.companybot.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * Chave e codificadores do JWT usado pela API REST.
 *
 * <p>Assina com HMAC-SHA256. A chave é derivada com SHA-256 de
 * {@code JWT_SECRET}, então qualquer tamanho de segredo gera os 256 bits
 * exigidos pelo algoritmo. Sem segredo configurado, uma chave aleatória
 * por processo é usada (tokens deixam de valer a cada reinício).</p>
 */
@Configuration
public class JwtConfig {

    private static final Logger log = LoggerFactory.getLogger(JwtConfig.class);

    @Bean
    public SecretKey jwtSecretKey(@Value("${app.api.jwt-secret:}") String configurado) {
        byte[] material;
        if (configurado != null && !configurado.isBlank()) {
            material = configurado.getBytes(StandardCharsets.UTF_8);
        } else {
            material = new byte[32];
            new SecureRandom().nextBytes(material);
            log.error("JWT_SECRET não configurado: os tokens da API serão invalidados a cada "
                    + "reinício e não funcionam entre instâncias. Defina JWT_SECRET no ambiente.");
        }
        try {
            byte[] derivado = MessageDigest.getInstance("SHA-256").digest(material);
            return new SecretKeySpec(derivado, "HmacSHA256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponível para derivar a chave JWT.", e);
        }
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(jwtSecretKey));
    }

    @Bean
    public JwtDecoder jwtDecoder(SecretKey jwtSecretKey) {
        return NimbusJwtDecoder.withSecretKey(jwtSecretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }
}
