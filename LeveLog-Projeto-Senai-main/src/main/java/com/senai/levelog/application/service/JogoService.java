package com.senai.levelog.application.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.senai.levelog.application.dto.rawg.ListaDeRAWGGamesDTO;
import com.senai.levelog.application.dto.rawg.ListaDeRAWGMoviesDTO;
import com.senai.levelog.application.dto.rawg.ListaDeRAWGScreenshotsDTO;
import com.senai.levelog.application.dto.rawg.RAWGGameDTO;
import com.senai.levelog.application.dto.response.ClipeDTO;
import com.senai.levelog.application.dto.response.ImagemDTO; // Importar o Mono
import com.senai.levelog.application.dto.response.JogoBuscadoDTO; // Importar o Tuple3 para agrupar os 3 resultados
import com.senai.levelog.application.dto.response.JogoListadoDTO;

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

    // ===== MÉTODO OTIMIZADO =====
    public JogoBuscadoDTO buscarJogo(Long id) {

        // 1. Criamos o Mono para buscar os detalhes do jogo
        Mono<RAWGGameDTO> monoGame = rawgWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/games/{id}")
                        .queryParam("key", apiKey)
                        .build(id))
                .retrieve()
                .bodyToMono(RAWGGameDTO.class);

        // 2. Criamos o Mono para buscar os vídeos (movies)
        Mono<ListaDeRAWGMoviesDTO> monoMovies = rawgWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/games/{id}/movies")
                        .queryParam("key", apiKey)
                        .build(id))
                .retrieve()
                .bodyToMono(ListaDeRAWGMoviesDTO.class);

        // 3. Criamos o Mono para buscar as screenshots
        Mono<ListaDeRAWGScreenshotsDTO> monoScreenshots = rawgWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/games/{id}/screenshots")
                        .queryParam("key", apiKey)
                        .build(id))
                .retrieve()
                .bodyToMono(ListaDeRAWGScreenshotsDTO.class);

        // 4. Usamos Mono.zip para executar os 3 Monos em PARALELO
        //    O .block() agora é chamado APENAS UMA VEZ, no final.
        Tuple3<RAWGGameDTO, ListaDeRAWGMoviesDTO, ListaDeRAWGScreenshotsDTO> tuple =
                Mono.zip(monoGame, monoMovies, monoScreenshots).block();

        // 5. Verificamos se o resultado existe e pegamos os dados
        if (tuple == null) {
            return null;
        }

        RAWGGameDTO gameResponse = tuple.getT1();
        ListaDeRAWGMoviesDTO moviesResponse = tuple.getT2();
        ListaDeRAWGScreenshotsDTO screenshotsResponse = tuple.getT3();

        // 6. Convertemos e retornamos o DTO
        return converterResponseParaJogoBuscadoDTO(gameResponse, moviesResponse, screenshotsResponse);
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

        if (rawgGame == null) return null; // Segurança extra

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
                                        m.data() != null ? m.data().max() : null // Adiciona verificação de nulidade para m.data()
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

        // --- ALTERAÇÕES AQUI ---
        return new JogoBuscadoDTO(
                rawgGame.id(),
                rawgGame.name(),
                rawgGame.released(),
                rawgGame.rating(),
                rawgGame.background_image(),
                rawgGame.description(), // <-- PASSE A DESCRIÇÃO AQUI
                plataformas,
                lojas,
                clipes,
                imagens,
                // Busca comentários reais ao invés de uma lista vazia
                comentarioService.listarComentariosPorJogo(rawgGame.id()) // <-- ALTERE ESTA LINHA (para Passo 3)
        );
    }
}