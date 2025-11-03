package com.senai.levelog.application.dto.request;

import com.senai.levelog.domain.entity.Comentario;

import java.time.LocalDateTime;

public record ComentarioRequestDTO(
        Long jogoId,
        String texto
) {
    public Comentario toEntity() {
        return Comentario.builder()
                .jogoId(jogoId)
                .texto(texto)
                .horaPublicacao(LocalDateTime.now())
                .ativo(true)
                .build();
    }
}
