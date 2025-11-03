package com.senai.levelog.application.dto.rawg;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RAWGScreenshotDTO(
        Long id,
        String name,
        String image,
        Integer width,
        Integer height
) {
}