package com.senai.levelog.application.dto.response;

import com.senai.levelog.domain.entity.Usuario;

import java.util.List;

public record UsuarioResponseDTO(
        Long id,
        String nome,
        String email,
        String senha,
        String imagemURL,
        List<Long> favoritados,
        List<ComentarioResponseDTO> comentarios
) {
    public static UsuarioResponseDTO fromEntity(Usuario usuario) {
        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getSenha(),
                usuario.getImagemURL(),
                usuario.getFavoritados(),
                usuario.getComentarios()
                        .stream()
                        .map(ComentarioResponseDTO::fromEntity)
                        .toList()
        );
    }
}
