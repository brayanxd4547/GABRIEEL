package com.senai.levelog.interface_ui.controller;

import com.senai.levelog.application.dto.response.JogoBuscadoDTO;
import com.senai.levelog.application.dto.response.JogoListadoDTO;
import com.senai.levelog.application.service.JogoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.List;

@RestController // Indica que esse é o Controller
@RequestMapping("/api/jogo") // Indica o endpoint que controla
@RequiredArgsConstructor // Necessário para inicializar o Service
@CrossOrigin("*")

public class JogoController {
    private final JogoService jogoService;

    @GetMapping
    public ResponseEntity<List<JogoListadoDTO>> listarJogos() {
        return ResponseEntity.ok(jogoService.listarJogos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<JogoBuscadoDTO> buscarJogo(@PathVariable Long id) {
        return ResponseEntity.ok(jogoService.buscarJogo(id));
    }
}
