package com.example.biblioteca.controller;

import com.example.biblioteca.AbstractIntegrationTest;
import com.example.biblioteca.model.Usuario;
import com.example.biblioteca.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UsuarioControllerE2EIT extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc; // Simula requisições HTTP para os controllers

    @Autowired
    private UsuarioRepository usuarioRepository; // Acesso direto ao MongoDB

    @BeforeEach
    void setUp() {
        usuarioRepository.deleteAll(); // Limpa o banco antes de cada teste para garantir isolamento e evitar interferências entre testes
    }

    @Test
    @DisplayName("Deve acessar a tela de cadastro livremente")
    void deveAcessarTelaCadastro() throws Exception {
        mockMvc.perform(get("/usuarios/cadastro")) // Requisição GET para a tela de cadastro
                .andExpect(status().isOk()) // Esperado que retorne 200 OK
                .andExpect(view().name("cadastro")); // Renderiza a view "cadastro"
    }

    @Test
    @DisplayName("Deve submeter o formulário de cadastro, salvar no MongoDB real e redirecionar para o login")
    void deveCadastrarUsuarioViaFormulario() throws Exception {
        usuarioRepository.deleteAll(); // Garante que não exista usuário prévio

        // Simula envio de formulário HTML para cadastro de usuário
        mockMvc.perform(post("/usuarios/cadastro")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("nome", "Matheus Teste")
                        .param("email", "matheus.e2e@email.com")
                        .param("senha", "minhasenha123")
                        .param("cep", "01001-000")
                        .param("logradouro", "Praça da Sé")
                        .param("numero", "100")
                        .param("complemento", "Apto 1")
                        .param("bairro", "Sé")
                        .param("cidade", "São Paulo")
                        .param("estado", "SP"))
                .andExpect(status().is3xxRedirection()) // Deve redirecionar após salvar
                .andExpect(redirectedUrl("/login?sucesso")); // Redireciona para login com flag de sucesso

        // Valida se o usuário foi realmente persistido no banco
        Optional<Usuario> usuarioSalvo = usuarioRepository.findByEmail("matheus.e2e@email.com");
        assertTrue(usuarioSalvo.isPresent(), "O usuário deveria ter sido salvo no banco real");
        assertEquals("Matheus Teste", usuarioSalvo.get().getNome());
        assertEquals("01001-000", usuarioSalvo.get().getCep());
        assertEquals("Praça da Sé", usuarioSalvo.get().getLogradouro());
        assertEquals("São Paulo", usuarioSalvo.get().getCidade());
        assertNotEquals("minhasenha123", usuarioSalvo.get().getSenha(),
                "A senha deve estar criptografada no banco");
    }

    @Test
    @DisplayName("Deve buscar CEP via API sem autenticação")
    void deveBuscarCepViaApi() throws Exception {
        mockMvc.perform(get("/usuarios/buscar-cep").param("cep", "01001000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.logradouro").value("Praça da Sé"))
                .andExpect(jsonPath("$.cidade").value("São Paulo"))
                .andExpect(jsonPath("$.estado").value("SP"));
    }
}
