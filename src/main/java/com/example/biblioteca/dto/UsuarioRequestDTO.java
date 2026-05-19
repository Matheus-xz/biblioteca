
package com.example.biblioteca.dto;

// Campos do fomrulário
public record UsuarioRequestDTO(
        String nome,
        String email,
        String senha,
        String cep,
        String logradouro,
        String numero,
        String complemento,
        String bairro,
        String cidade,
        String estado
) {}