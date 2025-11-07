package com.senai.levelog.interface_ui.controller;

import com.senai.levelog.application.dto.request.ComentarioRequestDTO;
import com.senai.levelog.application.dto.request.FavoritarRequestDTO;
import com.senai.levelog.application.dto.request.UsuarioLoginRequestDTO; // <-- IMPORT
import com.senai.levelog.application.dto.request.UsuarioRequestDTO;
import com.senai.levelog.application.dto.response.ComentarioResponseDTO;
import com.senai.levelog.application.dto.response.UsuarioResponseDTO;
import com.senai.levelog.application.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.security.auth.login.LoginException; // <-- IMPORT
import java.net.URI;
import java.util.List;

@RestController // Indica que esse é o Controller
@RequestMapping("/api/usuario") // Indica o endpoint que controla
@RequiredArgsConstructor // Necessário para inicializar o Service
@CrossOrigin("*") // <-- ADICIONEI ISSO PARA EVITAR ERROS DE CORS NO FRONTEND
public class UsuarioController {
    private final UsuarioService service;

    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> registrarUsuario(@Valid @RequestBody UsuarioRequestDTO dto) {
        return ResponseEntity // retorna o código de status
                .created(URI.create("api/usuario")) // status code: 201 (criado com êxito)
                .body(service.registrarUsuario(dto));
    }

    @PostMapping("/login")
    public ResponseEntity<UsuarioResponseDTO> loginUsuario(@Valid @RequestBody UsuarioLoginRequestDTO dto) {
        try {
            return ResponseEntity.ok(service.loginUsuario(dto));
        } catch (LoginException e) {
            return ResponseEntity.status(401).build(); // 401 Unauthorized
        }
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> listarTodosOsUsuarios() {
        return ResponseEntity
                .ok(service.listarTodosOsUsuarios()); // status code: 200 (encontrado com êxito)
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> buscarUsuario(@PathVariable Long id) {
        return ResponseEntity
                .ok(service.buscarUsuario(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> atualizarUsuario(@PathVariable Long id,
                                                               @Valid @RequestBody UsuarioRequestDTO dto) {
        return ResponseEntity
                .ok(service.atualizarUsuario(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> apagarUsuario(@PathVariable Long id) {
        service.apagarUsuario(id);
        return ResponseEntity
                .noContent() // status code: 204 (encontrado, sem conteúdo)
                .build();
    }

    @PostMapping("/{id}/comentar")
    public ResponseEntity<ComentarioResponseDTO> publicarComentario(@PathVariable Long id,
                                                                    @Valid @RequestBody ComentarioRequestDTO dto) {
        return ResponseEntity
                .ok(service.publicarComentario(id, dto));
    }

    @PostMapping("/{id}/favoritar")
    public ResponseEntity<List<Long>> favoritarJogo(@PathVariable Long id,
                                                    @Valid @RequestBody FavoritarRequestDTO dto) {
        return ResponseEntity
                .ok(service.favoritarJogo(id, dto));
    }

    @GetMapping("/{id}/favoritados")
    public ResponseEntity<List<Long>> listarTodosOsFavoritdadosDoUsuario(Long id) {
        return ResponseEntity
                .ok(service.listarTodosOsFavoritdadosDoUsuario(id)); // status code: 200 (encontrado com êxito)
    }
}