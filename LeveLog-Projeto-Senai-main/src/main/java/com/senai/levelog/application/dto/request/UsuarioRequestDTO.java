package com.senai.levelog.application.dto.request;

import com.senai.levelog.domain.entity.Usuario;

import java.util.List;

public record UsuarioRequestDTO(
        String nome,
        String email,
        String senha,
        String imagemURL
) {
    public Usuario toEntity() {
        return Usuario.builder()
                .id(null)
                .nome(nome)
                .email(email)
                .senha(senha)
                .imagemURL(imagemURL)
                .ativo(true)
                .favoritados(List.of())
                .comentarios(List.of())
                .build();
    }
}
