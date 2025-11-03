package com.senai.levelog.application.dto.rawg;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RAWGStoreDTO(
        Store store
) {
    public record Store(
            String name,
            String image_background
    ) {
    }
}