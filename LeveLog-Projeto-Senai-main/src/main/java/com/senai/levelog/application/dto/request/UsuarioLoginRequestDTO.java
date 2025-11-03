package com.senai.levelog.application.dto.request;

// NOVO RECORD PARA LOGIN
public record UsuarioLoginRequestDTO(
        String email,
        String senha
) {
}