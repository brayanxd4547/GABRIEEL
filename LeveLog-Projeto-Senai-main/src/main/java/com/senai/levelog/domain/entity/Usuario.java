package com.senai.levelog.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Builder
@AllArgsConstructor
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, length = 120)
    private String email;

    @Column(nullable = false, length = 120)
    private String senha;

    @Column(nullable = false)
    private String imagemURL;

    @Column(nullable = false)
    private Boolean ativo;

    @Column(nullable = false)
    private List<Long> favoritados;

    @OneToMany(mappedBy = "autor", cascade = CascadeType.ALL)
    private List<Comentario> comentarios;

    // Construtor para usuário removido
    public Usuario() {
        this.nome = "Removido";
        this.email = "usuario.removido@levelog.com";
        this.senha = "removido";
        this.imagemURL = "https://cdn-icons-png.flaticon.com/512/12225/12225935.png";
        this.ativo = false;
        this.favoritados = new ArrayList<>();
        this.comentarios = new ArrayList<>();
    }

    public void listarComentario(Comentario comentario) {
        comentarios.add(comentario);
    }

    public void favoritarJogo(Long jogoId) {
        favoritados.add(jogoId);
    }
}