package com.senai.levelog.application.service;

import java.util.List;

import com.senai.levelog.application.dto.rawg.*;
import com.senai.levelog.application.dto.response.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuple3;

@Service
@RequiredArgsConstructor
public class JogoService {
    private final WebClient rawgWebClient; // injetado pelo Spring
    private final ComentarioService comentarioService; // <-- ADICIONE ESTA LINHA (para Passo 3)

    @Value("${rawg.api.key}")
    private String apiKey;

    public List<JogoListadoDTO> listarJogos() {
        // Buscar a lista de "games" da RAWG
        ListaDeRAWGGamesDTO gamesResponse = rawgWebClient.get() // realiza GET à API do RAWG
                .uri(uriBuilder -> uriBuilder
                        .path("/games")
                        .queryParam("key", apiKey) // aplica a nossa key
                        .build())
                .retrieve() // retorna o JSON
                .bodyToMono(ListaDeRAWGGamesDTO.class) // converte JSON para objeto
                .block(); // interrompe a requisição
        if (gamesResponse == null || gamesResponse.results() == null)
            return List.of();

        // Converter cada RAWGGameDTO para JogoListadoDTO
        return gamesResponse.results().stream()
                .map(this::converterResponseParaJogoListadoDTO)
                .toList();
    }

    public JogoBuscadoDTO buscarJogo(Long id) {
        // Mono: busca assíncrona
        // Mono para buscar os detalhes do jogo
        Mono<RAWGGameDTO> monoDetails = rawgWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/games/{id}")
                        .queryParam("key", apiKey)
                        .build(id))
                .retrieve()
                .bodyToMono(RAWGGameDTO.class);

        // Mono para buscar os clipes
        Mono<ListaDeRAWGMoviesDTO> monoMovies = rawgWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/games/{id}/movies")
                        .queryParam("key", apiKey)
                        .build(id))
                .retrieve()
                .bodyToMono(ListaDeRAWGMoviesDTO.class);

        // Mono para buscar as imagens
        Mono<ListaDeRAWGScreenshotsDTO> monoScreenshots = rawgWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/games/{id}/screenshots")
                        .queryParam("key", apiKey)
                        .build(id))
                .retrieve()
                .bodyToMono(ListaDeRAWGScreenshotsDTO.class);

        // Mono.zip executar os 3 Monos em paralelo, chama .block() apenas uma vez
        Tuple3<RAWGGameDTO, ListaDeRAWGMoviesDTO, ListaDeRAWGScreenshotsDTO> gameTuple =
                Mono.zip(monoDetails, monoMovies, monoScreenshots).block();
        if (gameTuple == null) {
            return null;
        }

        RAWGGameDTO detailsResponse = gameTuple.getT1();
        ListaDeRAWGMoviesDTO moviesResponse = gameTuple.getT2();
        ListaDeRAWGScreenshotsDTO screenshotsResponse = gameTuple.getT3();

        return converterResponseParaJogoBuscadoDTO(detailsResponse, moviesResponse, screenshotsResponse);
    }

    private JogoListadoDTO converterResponseParaJogoListadoDTO(RAWGGameDTO rawgGame) {
        List<String> plataformas = rawgGame.platforms() == null ? List.of() :
                rawgGame.platforms().stream()
                        .map(p -> p.platform().name())
                        .toList();

        List<String> lojas = rawgGame.stores() == null ? List.of() :
                rawgGame.stores().stream()
                        .map(s -> s.store().name())
                        .toList();

        return new JogoListadoDTO(
                rawgGame.id(),
                rawgGame.name(),
                rawgGame.released(),
                rawgGame.rating(),
                rawgGame.background_image(),
                plataformas,
                lojas
        );
    }

    private JogoBuscadoDTO converterResponseParaJogoBuscadoDTO(RAWGGameDTO rawgGame, ListaDeRAWGMoviesDTO rawgMovies,
                                                               ListaDeRAWGScreenshotsDTO rawgScreenshots) {
        List<String> plataformas = rawgGame.platforms() == null ? List.of() :
                rawgGame.platforms().stream()
                        .map(p -> p.platform().name())
                        .toList();

        List<String> lojas = rawgGame.stores() == null ? List.of() :
                rawgGame.stores().stream()
                        .map(s -> s.store().name())
                        .toList();

        List<ClipeDTO> clipes = (rawgMovies == null || rawgMovies.results() == null) ? List.of() :
                rawgMovies.results().stream()
                        .map(m ->
                                new ClipeDTO(
                                        m.id(),
                                        rawgGame.id(),
                                        m.name(),
                                        m.preview(),
                                        m.data() != null ? m.data().max() : null
                                )
                        )
                        .toList();

        List<ImagemDTO> imagens = (rawgScreenshots == null || rawgScreenshots.results() == null) ? List.of() :
                rawgScreenshots.results().stream()
                        .map(s ->
                                new ImagemDTO(
                                        s.id(),
                                        rawgGame.id(),
                                        s.name(),
                                        s.image(),
                                        s.width(),
                                        s.height()
                                )
                        )
                        .toList();

        return new JogoBuscadoDTO(
                rawgGame.id(),
                rawgGame.name(),
                rawgGame.released(),
                rawgGame.rating(),
                rawgGame.background_image(),
                rawgGame.description(),
                plataformas,
                lojas,
                clipes,
                imagens,
                comentarioService.listarComentariosPorJogo(rawgGame.id())
        );
    }
}