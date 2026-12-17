package com.companybot.web;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PaginasPublicasIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void homeRenderizaSemErro() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("CompanyBot")))
                .andExpect(content().string(containsString("Soluções com ferramentas Open Source")));
    }

    @Test
    void listagemDeAulasRenderizaDestaquesEFiltros() throws Exception {
        mockMvc.perform(get("/aulas"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Aulas e Dicas")))
                .andExpect(content().string(containsString("git-rebase-vs-merge")));

        mockMvc.perform(get("/aulas").param("busca", "rebase"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("git-rebase-vs-merge")));
    }

    @Test
    void trilhaJavaRESTApareceNoSegmentoJava() throws Exception {
        mockMvc.perform(get("/aulas").param("categoria", "Java"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Java: base de uma API REST em camadas")))
                .andExpect(content().string(not(containsString("JavaScript: async/await"))));

        mockMvc.perform(get("/aulas/java-api-rest-em-camadas"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("ProblemDetail")))
                .andExpect(content().string(containsString("/rs/apoio/semana-1-rest-java.html")));
    }

    @Test
    void materialInterativoDaAulaJavaEstaDisponivel() throws Exception {
        mockMvc.perform(get("/rs/apoio/semana-1-rest-java.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Simulador de API REST")));
    }

    @Test
    void continuacaoFlywayApareceNoSegmentoJava() throws Exception {
        mockMvc.perform(get("/aulas").param("categoria", "Java"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Java: PostgreSQL, Flyway e testes")))
                .andExpect(content().string(not(containsString("JavaScript: async/await"))));

        mockMvc.perform(get("/aulas/java-postgresql-flyway-testes"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("flyway_schema_history")))
                .andExpect(content().string(containsString("/rs/apoio/semana-2-postgresql-flyway.html")))
                .andExpect(content().string(containsString("Semana 2</a>")));
    }

    @Test
    void materialInterativoDaContinuacaoEstaDisponivel() throws Exception {
        mockMvc.perform(get("/rs/apoio/semana-2-postgresql-flyway.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Aplicar V1 (CREATE TABLE)")));
    }

    @Test
    void trilhaDockerApareceNoSegmentoJava() throws Exception {
        mockMvc.perform(get("/aulas").param("categoria", "Java"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Java: Dockerfile multi-stage e Docker Compose")))
                .andExpect(content().string(not(containsString("JavaScript: async/await"))));

        mockMvc.perform(get("/aulas/java-docker-multi-stage-compose"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("service_healthy")))
                .andExpect(content().string(containsString("/rs/apoio/semana-3-docker-multi-stage.html")));
    }

    @Test
    void materialInterativoDaSemana3EstaDisponivel() throws Exception {
        mockMvc.perform(get("/rs/apoio/semana-3-docker-multi-stage.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("docker compose up --build")));
    }

    @Test
    void segmentoJavaListaAsSemanasDaTrilha() throws Exception {
        mockMvc.perform(get("/aulas").param("categoria", "Java"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Spring AI")))
                .andExpect(content().string(containsString("custos de IA")))
                .andExpect(content().string(not(containsString("JavaScript: async/await"))));
    }

    @Test
    void paginaDaTrilhaJavaListaAsOitoSemanas() throws Exception {
        mockMvc.perform(get("/trilhas/java"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Trilha Java")))
                .andExpect(content().string(containsString("Semana 1")))
                .andExpect(content().string(containsString("Semana 8")))
                .andExpect(content().string(containsString("/rs/apoio/semana-1-rest-java.html")))
                .andExpect(content().string(containsString("/rs/apoio/semana-8-observabilidade-final.html")));

        mockMvc.perform(get("/trilhas/inexistente"))
                .andExpect(status().is3xxRedirection());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "java-redes-logs-diagnostico-docker",
            "java-spring-ai-prompt-estruturado",
            "java-rag-embeddings-busca-semantica",
            "java-resiliencia-timeout-retry-fallback",
            "java-observabilidade-custos-entrega-final"
    })
    void aulasDasSemanas4a8Renderizam(String slug) throws Exception {
        mockMvc.perform(get("/aulas/" + slug))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/rs/apoio/")));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "semana-4-redes-logs-diagnostico",
            "semana-5-spring-ai-prompts",
            "semana-6-rag-embeddings",
            "semana-7-resiliencia-retry-fallback",
            "semana-8-observabilidade-final"
    })
    void materialInterativoDasSemanas4a8EstaDisponivel(String arquivo) throws Exception {
        mockMvc.perform(get("/rs/apoio/" + arquivo + ".html"))
                .andExpect(status().isOk());
    }

    @Test
    void detalheDaAulaRenderizaConteudo() throws Exception {
        mockMvc.perform(get("/aulas/git-rebase-vs-merge"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Git: principais comandos")))
                .andExpect(content().string(containsString("Documentação oficial do Git")))
                .andExpect(content().string(containsString("https://git-scm.com/docs")));
    }

    @Test
    void slugInexistenteRedirecionaParaListagem() throws Exception {
        mockMvc.perform(get("/aulas/nao-existe"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/aulas"));
    }

    @Test
    void paginasDeAutenticacaoRenderizam() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Entrar")));

        mockMvc.perform(get("/cadastrar"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Criar Conta")));

        mockMvc.perform(get("/forgot"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Recuperar senha")));
    }

    @Test
    void contatoRenderizaSemMapaQuandoNaoHaChave() throws Exception {
        mockMvc.perform(get("/contato"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Rua São Nocásio, 211")));
    }

    @Test
    void areaRestritaRedirecionaParaLogin() throws Exception {
        mockMvc.perform(get("/profile"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));
    }

    @Test
    @WithMockUser
    void rotaInexistenteRetornaPagina404Amigavel() throws Exception {
        mockMvc.perform(get("/rota-que-nao-existe"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("Página não encontrada")))
                .andExpect(content().string(containsString("/rota-que-nao-existe")));
    }
}
