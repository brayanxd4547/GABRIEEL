package com.senai.levelog.application.dto.rawg;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RAWGMovieDTO(
        Long id,
        String name,
        String preview,
        Data data
) {
    public record Data(
            String max
    ){
    }
}