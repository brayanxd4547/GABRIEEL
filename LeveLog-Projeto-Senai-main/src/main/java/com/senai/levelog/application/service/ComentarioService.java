package com.senai.levelog.application.service;

import com.senai.levelog.application.dto.request.ComentarioRequestDTO;
import com.senai.levelog.application.dto.response.ComentarioResponseDTO;
import com.senai.levelog.domain.entity.Comentario;
import com.senai.levelog.domain.entity.Usuario;
import com.senai.levelog.domain.repository.ComentarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ComentarioService {
    private final ComentarioRepository repository;

    // CREATE
    public ComentarioResponseDTO registrarComentario(Usuario autor, ComentarioRequestDTO dto) {
        Comentario novoComentario = dto.toEntity();
        novoComentario.setAutor(autor);

        System.out.println("Autor: " + novoComentario.getAutor());
        System.out.println("Autor ID: " + (novoComentario.getAutor() != null ? novoComentario.getAutor().getId() : null));

        return ComentarioResponseDTO.fromEntity(repository.save(novoComentario));
    }

    // READ
    @Transactional(readOnly = true)
    public List<ComentarioResponseDTO> listarTodosOsComentarios() {
        return repository
                .findAll()
                .stream()
                .map(ComentarioResponseDTO::fromEntity)
                .toList();
    }

    // --- ADICIONE ESTE MÉTODO ---
    @Transactional(readOnly = true)
    public List<ComentarioResponseDTO> listarComentariosPorJogo(Long jogoId) {
        return repository.findAllByJogoIdAndAtivoTrue(jogoId)
                .stream()
                .map(ComentarioResponseDTO::fromEntity)
                .toList();
    }
    // --- FIM DO NOVO MÉTODO ---

    @Transactional(readOnly = true)
    public ComentarioResponseDTO buscarComentario(Long id) {
        return ComentarioResponseDTO.fromEntity(procurarComentario(id));
    }

    // UPDATE
    public ComentarioResponseDTO editarComentario(Long id, ComentarioRequestDTO dto) {
        Comentario comentario = procurarComentario(id);

        comentario.setTexto(dto.texto());

        return ComentarioResponseDTO.fromEntity(repository.save(comentario));
    }

    // DELETE
    public void apagarComentario(Long id) {
        Comentario comentario = procurarComentario(id);

        comentario.setAtivo(false);

        repository.save(comentario);
    }

    public Comentario procurarComentario(Long id) {
        return repository
                .findByIdAndAtivoTrue(id)
                .orElseThrow();
    }
}