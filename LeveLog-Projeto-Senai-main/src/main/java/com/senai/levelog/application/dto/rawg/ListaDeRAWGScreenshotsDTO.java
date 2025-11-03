package com.senai.levelog.application.dto.rawg;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ListaDeRAWGScreenshotsDTO(
        List<RAWGScreenshotDTO> results
) {
}