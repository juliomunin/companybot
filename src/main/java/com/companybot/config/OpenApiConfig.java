package com.companybot.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Metadados da documentação OpenAPI publicada em /v3/api-docs e /swagger-ui.html. */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI companybotOpenApi(@Value("${app.site.name:CompanyBot}") String nome) {
        return new OpenAPI()
                .info(new Info()
                        .title(nome + " API")
                        .version("v1")
                        .description("API REST do site " + nome + ": aulas, contato, "
                                + "autenticação, perfil e importação de IPTU."))
                .components(new Components()
                        .addSecuritySchemes("bearer-jwt", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
