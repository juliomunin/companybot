package com.companybot.config;

import com.companybot.api.ApiAccessDeniedHandler;
import com.companybot.api.ApiAuthenticationEntryPoint;
import com.companybot.api.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.NegatedRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Value("${app.security.bcrypt-cost:12}")
    private int bcryptCost;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(bcryptCost);
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           JwtDecoder jwtDecoder,
                                           ApiAuthenticationEntryPoint apiEntryPoint,
                                           ApiAccessDeniedHandler apiAccessDeniedHandler) throws Exception {
        http
            // A API é stateless (Bearer token); o site continua com CSRF.
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/upload", "/upload/**").hasRole("ADMIN")
                .requestMatchers("/api/v1/upload", "/api/v1/upload/**").hasRole("ADMIN")
                .requestMatchers(
                    "/", "/index",
                    "/login", "/cadastrar", "/registrar",
                    "/forgot", "/reset",
                    "/contato",
                    "/aulas", "/aulas/**",
                    "/trilhas", "/trilhas/**",
                    "/error",
                    "/api/v1/auth/**",
                    "/api/v1/aulas", "/api/v1/aulas/**",
                    "/api/v1/trilhas", "/api/v1/trilhas/**",
                    "/api/v1/contato",
                    "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html",
                    "/actuator/health", "/actuator/health/**",
                    "/rs/**", "/css/**", "/js/**", "/images/**"
                ).permitAll()
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("deslogin")
                .passwordParameter("despassword")
                .defaultSuccessUrl("/profile", true)
                .failureUrl("/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout", "POST"))
                .logoutSuccessUrl("/")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
            )
            .addFilterBefore(new JwtAuthenticationFilter(jwtDecoder),
                    UsernamePasswordAuthenticationFilter.class)
            .exceptionHandling(exception -> exception
                // API: 401/403 em JSON. Site: redireciona para a página de login.
                .defaultAuthenticationEntryPointFor(apiEntryPoint,
                        new AntPathRequestMatcher("/api/**"))
                .defaultAuthenticationEntryPointFor(new LoginUrlAuthenticationEntryPoint("/login"),
                        new NegatedRequestMatcher(new AntPathRequestMatcher("/api/**")))
                .defaultAccessDeniedHandlerFor(apiAccessDeniedHandler,
                        new AntPathRequestMatcher("/api/**"))
            );

        return http.build();
    }
}
