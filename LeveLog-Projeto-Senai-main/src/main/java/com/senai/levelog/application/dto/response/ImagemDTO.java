package com.senai.levelog.application.dto.response;

public record ImagemDTO(
        Long id,
        Long jogoId,
        String nome,
        String imagemURL,
        Integer largura,
        Integer altura
) {
}