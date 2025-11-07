package com.senai.levelog.application.service;

import com.senai.levelog.application.dto.request.ComentarioRequestDTO;
import com.senai.levelog.application.dto.request.FavoritarRequestDTO;
import com.senai.levelog.application.dto.request.UsuarioLoginRequestDTO; // <-- IMPORT
import com.senai.levelog.application.dto.request.UsuarioRequestDTO;
import com.senai.levelog.application.dto.response.ComentarioResponseDTO;
import com.senai.levelog.application.dto.response.UsuarioResponseDTO;
import com.senai.levelog.domain.entity.Usuario;
import com.senai.levelog.domain.repository.UsuarioRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.security.auth.login.LoginException; // <-- IMPORT
import java.util.List;
import java.util.Optional; // <-- IMPORT

@Service
@RequiredArgsConstructor
public class UsuarioService {
    private final UsuarioRepository repository;
    private final ComentarioService comentarioService;

    // CREATE
    public UsuarioResponseDTO registrarUsuario(UsuarioRequestDTO dto) {
        // --- CORREÇÃO: VERIFICAR POR EMAIL, NÃO POR NOME ---
        Optional<Usuario> usuarioExistente = repository
                .findByEmailAndAtivoTrue(dto.email());

        if (usuarioExistente.isPresent()) {
            throw new IllegalArgumentException("Email já cadastrado.");
        }

        Usuario novoUsuario = repository.save(dto.toEntity());
        return UsuarioResponseDTO.fromEntity(novoUsuario);
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDTO loginUsuario(UsuarioLoginRequestDTO dto) throws LoginException {
        Usuario usuario = repository.findByEmailAndAtivoTrue(dto.email())
                .orElseThrow(() -> new LoginException("Usuário ou senha inválidos."));

        // Verificação de senha simples (NÃO FAÇA ISSO EM PRODUÇÃO - USE BCrypt)
        if (!usuario.getSenha().equals(dto.senha())) {
            throw new LoginException("Usuário ou senha inválidos.");
        }

        return UsuarioResponseDTO.fromEntity(usuario);
    }

    // READ
    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> listarTodosOsUsuarios() {
        return repository
                .findAllByAtivoTrue()
                .stream()
                .map(UsuarioResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDTO buscarUsuario(Long id) {
        return UsuarioResponseDTO.fromEntity(procurarUsuarioAtivo(id));
    }

    // UPDATE
    public UsuarioResponseDTO atualizarUsuario(Long id, UsuarioRequestDTO dto) {
        Usuario usuario = procurarUsuarioAtivo(id);

        usuario.setNome(dto.nome());
        usuario.setEmail(dto.email());
        usuario.setSenha(dto.senha());
        usuario.setImagemURL(dto.imagemURL());

        return UsuarioResponseDTO.fromEntity(repository.save(usuario));
    }

    // DELETE
    public void apagarUsuario(Long id) {
        Usuario usuario = procurarUsuarioAtivo(id);

        usuario.setAtivo(false);
        usuario.getComentarios()
                .forEach(c -> c.setAutor(
                        repository
                                .findById(-1L)
                                .orElseThrow(() -> new IllegalStateException(
                                        "Usuário 'Removido' não encontrado."
                                ))
                ));

        repository.save(usuario);
    }

    @Transactional
    public ComentarioResponseDTO publicarComentario(Long id, ComentarioRequestDTO dto) {
        Usuario autor = procurarUsuarioAtivo(id);
        ComentarioResponseDTO comentarioRegistrado = comentarioService.registrarComentario(autor, dto);
        autor.listarComentario(comentarioService.procurarComentario(comentarioRegistrado.id()));
        return comentarioRegistrado;
    }

    @Transactional
    public List<Long> favoritarJogo(Long id, FavoritarRequestDTO dto) {
        Usuario usuario = procurarUsuarioAtivo(id);
        usuario.favoritarJogo(dto.jogoId());
        return usuario.getFavoritados();
    }

    @Transactional(readOnly = true)
    public List<Long> listarTodosOsFavoritdadosDoUsuario(Long id) {
        Usuario usuario = procurarUsuarioAtivo(id);
        return usuario.getFavoritados();
    }

    // Mét0do auxiliar para as requisições
    private Usuario procurarUsuarioAtivo(Long id) {
        return repository
                .findByIdAndAtivoTrue(id)
                .orElseThrow();
    }

    // Mét0do auxiliar para criar usuário "Removido"
    @PostConstruct
    private void criarUsuarioRemovido() {
        repository.findByEmail("usuario.removido@levelog.com")
                .orElseGet(() -> {
                    Usuario novoRemovido = new Usuario();
                    return repository.save(novoRemovido);
                });
    }
}