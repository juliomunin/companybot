package com.companybot.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * Emite os tokens JWT consumidos pela API REST. A validação fica a cargo
 * do resource server do Spring Security (ver {@code SecurityConfig}).
 */
@Service
public class JwtService {

    private final JwtEncoder encoder;
    private final String issuer;
    private final Duration validade;

    public JwtService(JwtEncoder encoder,
                      @Value("${app.api.jwt-issuer:companybot}") String issuer,
                      @Value("${app.api.jwt-expiration-minutes:60}") long validadeMinutos) {
        this.encoder = encoder;
        this.issuer = issuer;
        this.validade = Duration.ofMinutes(validadeMinutos);
    }

    /** Gera um token para uma autenticação já validada. */
    public String gerar(Authentication autenticacao) {
        Instant agora = Instant.now();
        List<String> papeis = autenticacao.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .issuedAt(agora)
                .expiresAt(agora.plus(validade))
                .subject(autenticacao.getName())
                .claim("roles", papeis)
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public long validadeEmSegundos() {
        return validade.toSeconds();
    }
}
