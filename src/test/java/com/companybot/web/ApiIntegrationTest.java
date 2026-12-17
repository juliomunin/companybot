package com.companybot.web;

import com.companybot.service.MailService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.hasItem;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MailService mailService;

    @Test
    void documentacaoOpenApiDisponivel() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("/api/v1/aulas")));
    }

    @Test
    void listagemDeAulasEmJson() throws Exception {
        mockMvc.perform(get("/api/v1/aulas").param("categoria", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].slug", hasItem("java-api-rest-em-camadas")))
                .andExpect(jsonPath("$[*].slug", hasItem("java-postgresql-flyway-testes")))
                .andExpect(jsonPath("$[*].categoria", hasItem("Java")))
                .andExpect(jsonPath("$[0].secoes").doesNotExist());
    }

    @Test
    void detalheDaAulaEmJson() throws Exception {
        mockMvc.perform(get("/api/v1/aulas/java-postgresql-flyway-testes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug").value("java-postgresql-flyway-testes"))
                .andExpect(jsonPath("$.categoria").value("Java"))
                .andExpect(jsonPath("$.secoes").isArray());
    }

    @Test
    void aulaInexistenteRetorna404EmJson() throws Exception {
        mockMvc.perform(get("/api/v1/aulas/nao-existe"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Não encontrado"));
    }

    @Test
    void fluxoDeAutenticacaoPorToken() throws Exception {
        String email = "api-" + UUID.randomUUID() + "@example.com";
        String registro = objectMapper.writeValueAsString(Map.of(
                "nome", "Usuário API",
                "deslogin", email,
                "despassword", "senha123"));

        mockMvc.perform(post("/api/v1/auth/registrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registro))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.mensagem").exists());

        MvcResult login = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "deslogin", email,
                                "despassword", "senha123"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.accessToken").exists())
                .andReturn();

        JsonNode corpo = objectMapper.readTree(login.getResponse().getContentAsString());
        String token = corpo.get("accessToken").asText();

        mockMvc.perform(get("/api/v1/perfil").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deslogin").value(email));

        mockMvc.perform(get("/api/v1/perfil"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void loginComSenhaErradaRetorna401() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "deslogin", "ninguem@example.com",
                                "despassword", "errada"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void contatoInvalidoRetorna400ComErrosPorCampo() throws Exception {
        mockMvc.perform(post("/api/v1/contato")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Fulano\",\"email\":\"invalido\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.message").exists());
    }

    @Test
    void contatoValidoRetorna202() throws Exception {
        when(mailService.enviarContato(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(true);

        mockMvc.perform(post("/api/v1/contato")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Fulano",
                                "email", "fulano@example.com",
                                "message", "Olá!"))))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.mensagem").exists());
    }

    @Test
    void contatoComFalhaDeEnvioRetorna503() throws Exception {
        when(mailService.enviarContato(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(false);

        mockMvc.perform(post("/api/v1/contato")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Fulano",
                                "email", "fulano@example.com",
                                "message", "Olá!"))))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503));
    }

    @Test
    void uploadSemTokenRetorna401() throws Exception {
        mockMvc.perform(multipart("/api/v1/upload")
                        .file(new MockMultipartFile("file", "iptu.csv", "text/csv",
                                "a;b;c".getBytes())))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    void uploadComUsuarioComumRetorna403() throws Exception {
        mockMvc.perform(multipart("/api/v1/upload")
                        .file(new MockMultipartFile("file", "iptu.csv", "text/csv",
                                "a;b;c".getBytes())))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void trilhaJavaVemOrdenadaNaApi() throws Exception {
        mockMvc.perform(get("/api/v1/trilhas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].categoria").value("Java"))
                .andExpect(jsonPath("$[0].totalSemanas").value(8));

        mockMvc.perform(get("/api/v1/trilhas/Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categoria").value("Java"))
                .andExpect(jsonPath("$.totalSemanas").value(8))
                .andExpect(jsonPath("$.semanas[0].semana").value(1))
                .andExpect(jsonPath("$.semanas[0].materialUrl")
                        .value("/rs/apoio/semana-1-rest-java.html"))
                .andExpect(jsonPath("$.semanas[7].semana").value(8))
                .andExpect(jsonPath("$.semanas[7].materialUrl")
                        .value("/rs/apoio/semana-8-observabilidade-final.html"));

        mockMvc.perform(get("/api/v1/trilhas/inexistente"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
