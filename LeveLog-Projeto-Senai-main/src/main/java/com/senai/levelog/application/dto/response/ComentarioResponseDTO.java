package com.senai.levelog.application.dto.response;

import com.senai.levelog.domain.entity.Comentario;

import java.time.LocalDateTime;

public record ComentarioResponseDTO(
        Long id,
        Long autorId,
        Long jogoId,
        String texto,
        LocalDateTime horaPublicacao
) {
    public static ComentarioResponseDTO fromEntity(Comentario comentario) {
        return new ComentarioResponseDTO(
                comentario.getId(),
                comentario.getAutor().getId(),
                comentario.getJogoId(),
                comentario.getTexto(),
                comentario.getHoraPublicacao()
        );
    }
}
