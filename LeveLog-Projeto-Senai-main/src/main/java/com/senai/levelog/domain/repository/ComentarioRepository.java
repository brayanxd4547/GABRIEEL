package com.senai.levelog.domain.repository;

import com.senai.levelog.domain.entity.Comentario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List; // <-- ADICIONE ESTA LINHA
import java.util.Optional;

@Repository
public interface ComentarioRepository extends JpaRepository<Comentario, Long> {
    Optional<Comentario> findByIdAndAtivoTrue(Long id);

    // --- ADICIONE ESTE MÉTODO ---
    List<Comentario> findAllByJogoIdAndAtivoTrue(Long jogoId);
}