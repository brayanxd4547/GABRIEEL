package com.senai.levelog.application.dto.rawg;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RAWGGameDTO(
        Long id,
        String name,
        String released,
        Double rating,
        String description,
        String background_image,
        List<RAWGPlatformDTO> platforms,
        List<RAWGStoreDTO> stores
) {
}