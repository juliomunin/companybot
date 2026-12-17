package com.companybot.api;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Autentica requisições que trazem "Authorization: Bearer &lt;jwt&gt;".
 *
 * <p>Um filtro próprio (em vez do resource server do Spring Security) evita
 * que a API mude o tratamento de não autenticado das páginas HTML do site:
 * aqui, token ausente ou inválido simplesmente segue para a autorização,
 * que decide entre 401 em JSON (API) e redirecionar para o login (site).</p>
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtDecoder jwtDecoder;

    public JwtAuthenticationFilter(JwtDecoder jwtDecoder) {
        this.jwtDecoder = jwtDecoder;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith("Bearer ")
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                Jwt jwt = jwtDecoder.decode(header.substring(7));
                JwtAuthenticationToken autenticacao = converter(jwt);
                autenticacao.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(autenticacao);
            } catch (JwtException excecao) {
                SecurityContextHolder.clearContext();
                logger.debug("Token JWT inválido: " + excecao.getMessage());
            }
        }
        filterChain.doFilter(request, response);
    }

    /** Converte o claim "roles" (gravado por JwtService) em autoridades. */
    private JwtAuthenticationToken converter(Jwt jwt) {
        List<String> papeis = jwt.getClaimAsStringList("roles");
        List<GrantedAuthority> autoridades = papeis == null ? List.of() : papeis.stream()
                .map(SimpleGrantedAuthority::new)
                .map(GrantedAuthority.class::cast)
                .toList();
        return new JwtAuthenticationToken(jwt, autoridades, jwt.getSubject());
    }
}
