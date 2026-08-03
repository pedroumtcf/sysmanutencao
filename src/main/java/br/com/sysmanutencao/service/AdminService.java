package br.com.sysmanutencao.service;

import br.com.sysmanutencao.dto.UsuarioResponseDTO;
import br.com.sysmanutencao.model.Mensagem;
import br.com.sysmanutencao.model.PostTrabalho;
import br.com.sysmanutencao.model.Usuario;
import br.com.sysmanutencao.repository.ComentarioPostRepository;
import br.com.sysmanutencao.repository.MensagemRepository;
import br.com.sysmanutencao.repository.PostTrabalhoRepository;
import br.com.sysmanutencao.repository.UsuarioRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {

    private final UsuarioRepository usuarioRepository;
    private final PostTrabalhoRepository postRepository;
    private final ComentarioPostRepository comentarioRepository;
    private final MensagemRepository mensagemRepository;

    public AdminService(UsuarioRepository usuarioRepository,
                        PostTrabalhoRepository postRepository,
                        ComentarioPostRepository comentarioRepository,
                        MensagemRepository mensagemRepository) {
        this.usuarioRepository    = usuarioRepository;
        this.postRepository       = postRepository;
        this.comentarioRepository = comentarioRepository;
        this.mensagemRepository   = mensagemRepository;
    }

    // ── USUÁRIOS ──
    public List<UsuarioResponseDTO> listarUsuarios() {
        return usuarioRepository.findAll().stream()
                .map(UsuarioResponseDTO::new)
                .collect(Collectors.toList());
    }

    @Transactional
    public UsuarioResponseDTO definirBloqueio(Long id, boolean bloquear) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado."));
        if ("admin".equalsIgnoreCase(u.getTipoUsuario())) {
            throw new RuntimeException("Não é permitido bloquear um administrador.");
        }
        u.setBloqueado(bloquear);
        usuarioRepository.save(u);
        return new UsuarioResponseDTO(u);
    }

    @Transactional
    public void excluirUsuario(Long id) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado."));
        if ("admin".equalsIgnoreCase(u.getTipoUsuario())) {
            throw new RuntimeException("Não é permitido excluir um administrador.");
        }
        List<PostTrabalho> posts =
                postRepository.findByProfissionalEmailOrderByDataPublicacaoDesc(u.getEmail());
        if (!posts.isEmpty()) {
            postRepository.deleteAll(posts);
        }
        usuarioRepository.delete(u);
    }

    // ── CONVERSAS / MENSAGENS ──
    public List<Mensagem> listarTodasMensagens() {
        return mensagemRepository.findAll();
    }

    public List<Mensagem> listarConversa(String email1, String email2) {
        return mensagemRepository
                .findByRemetenteEmailAndDestinatarioEmailOrDestinatarioEmailAndRemetenteEmail(
                        email1, email2, email1, email2);
    }

    public void excluirMensagem(Long id) {
        if (!mensagemRepository.existsById(id)) {
            throw new RuntimeException("Mensagem não encontrada.");
        }
        mensagemRepository.deleteById(id);
    }

    @Transactional
    public int excluirConversa(String email1, String email2) {
        List<Mensagem> conversa = listarConversa(email1, email2);
        mensagemRepository.deleteAll(conversa);
        return conversa.size();
    }

    // ── POSTS / COMENTÁRIOS ──
    public List<PostTrabalho> listarTodosPosts() {
        return postRepository.findAllByOrderByDataPublicacaoDesc();
    }

    @Transactional
    public void excluirPost(Long id) {
        PostTrabalho post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post não encontrado."));
        postRepository.delete(post);
    }

    public void excluirComentario(Long id) {
        if (!comentarioRepository.existsById(id)) {
            throw new RuntimeException("Comentário não encontrado.");
        }
        comentarioRepository.deleteById(id);
    }
}