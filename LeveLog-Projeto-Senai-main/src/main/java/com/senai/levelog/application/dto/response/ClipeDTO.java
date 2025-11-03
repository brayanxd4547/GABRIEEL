package com.senai.levelog.application.dto.response;

public record ClipeDTO(
        Long id,
        Long jogoId,
        String nome,
        String imagemPreviewURL,
        String clipeURL
) {
}
