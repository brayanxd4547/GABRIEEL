package com.senai.levelog.interface_ui.controller;

import com.senai.levelog.application.dto.request.ComentarioRequestDTO;
import com.senai.levelog.application.dto.response.ComentarioResponseDTO;
import com.senai.levelog.application.service.ComentarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // Indica que esse é o Controller
@RequestMapping("/api/comentario") // Indica o endpoint que controla
@RequiredArgsConstructor // Necessário para inicializar o Service
@CrossOrigin("*") // <-- ADICIONEI ISSO PARA EVITAR ERROS DE CORS NO FRONTEND
public class ComentarioController {
    private final ComentarioService service;

    @GetMapping
    public ResponseEntity<List<ComentarioResponseDTO>> listarTodosOsComentarios() {
        return ResponseEntity
                .ok(service.listarTodosOsComentarios()); // status code: 200 (encontrado com êxito)
    }

    // --- ADICIONE ESTE ENDPOINT ---
    @GetMapping("/jogo/{jogoId}")
    public ResponseEntity<List<ComentarioResponseDTO>> listarComentariosPorJogo(@PathVariable Long jogoId) {
        return ResponseEntity
                .ok(service.listarComentariosPorJogo(jogoId));
    }
    // --- FIM DO NOVO ENDPOINT ---

    @GetMapping("/{id}")
    public ResponseEntity<ComentarioResponseDTO> buscarComentario(@PathVariable Long id) {
        return ResponseEntity
                .ok(service.buscarComentario(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ComentarioResponseDTO> atualizarComentario(@PathVariable Long id,
                                                                     @Valid @RequestBody ComentarioRequestDTO dto) {
        return ResponseEntity
                .ok(service.editarComentario(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> apagarComentario(@PathVariable Long id) {
        service.apagarComentario(id);
        return ResponseEntity
                .noContent() // status code: 204 (encontrado, sem conteúdo)
                .build();
    }
}