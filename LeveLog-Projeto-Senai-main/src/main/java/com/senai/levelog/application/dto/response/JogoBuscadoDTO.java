package com.senai.levelog.application.dto.response;

import java.util.List;

public record JogoBuscadoDTO(
        Long id,
        String nome,
        String lancamento,
        Double avaliacao,
        String imagemURL,
        String description, // <-- ADICIONE ESTA LINHA
        List<String> plataformas,
        List<String> lojas,
        List<ClipeDTO> clipes,
        List<ImagemDTO> imagens,
        List<ComentarioResponseDTO> comentarios
) {
}