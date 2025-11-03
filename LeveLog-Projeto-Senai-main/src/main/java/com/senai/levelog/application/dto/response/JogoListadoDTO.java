package com.senai.levelog.application.dto.response;

import java.util.List;

public record JogoListadoDTO(
        Long id,
        String nome,
        String lancamento,
        Double avaliacao,
        String imagemURL,
        List<String> plataformas,
        List<String> lojas
) {
}
