package com.senai.levelog.application.dto.rawg;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RAWGPlatformDTO(
        Platform platform
) {
    public record Platform(
            String name,
            String background_image
    ) {
    }
}