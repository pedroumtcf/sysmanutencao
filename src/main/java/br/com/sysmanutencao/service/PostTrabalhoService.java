package br.com.sysmanutencao.service;

import br.com.sysmanutencao.model.ComentarioPost;
import br.com.sysmanutencao.model.PostTrabalho;
import br.com.sysmanutencao.model.Usuario;
import br.com.sysmanutencao.repository.ComentarioPostRepository;
import br.com.sysmanutencao.repository.PostTrabalhoRepository;
import br.com.sysmanutencao.repository.UsuarioRepository;
import br.com.sysmanutencao.util.ImagemValidator;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class PostTrabalhoService {

    private final PostTrabalhoRepository postRepo;
    private final ComentarioPostRepository comentarioRepo;
    private final UsuarioRepository usuarioRepository;

    public PostTrabalhoService(PostTrabalhoRepository postRepo,
                               ComentarioPostRepository comentarioRepo,
                               UsuarioRepository usuarioRepository) {
        this.postRepo = postRepo;
        this.comentarioRepo = comentarioRepo;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public PostTrabalho criarPost(PostTrabalho post) {
        if (post.getProfissionalEmail() != null && !post.getProfissionalEmail().isBlank()) {
            Usuario profissional = usuarioRepository.findByEmail(post.getProfissionalEmail());
            if (profissional != null) {
                if (profissional.getCidade() != null) {
                    post.setCidadeProfissional(profissional.getCidade().trim());
                }
                // ✅ Sincroniza o avatar com a foto de perfil atual do profissional
                post.setProfissionalFoto(profissional.getFotoPerfil());
            }
        }
        return postRepo.save(post);
    }

    @Transactional
    public PostTrabalho salvarFoto(Long postId, MultipartFile foto) throws Exception {
        PostTrabalho post = postRepo.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post não encontrado."));

        // ✅ Valida por magic bytes — não confia no Content-Type do cliente
        ImagemValidator.validar(foto);

        String contentType = foto.getContentType() != null ? foto.getContentType() : "image/jpeg";
        String base64 = Base64.getEncoder().encodeToString(foto.getBytes());
        String dataUri = "data:" + contentType + ";base64," + base64;

        post.setFotoBase64(dataUri);
        post.setFotoNome(foto.getOriginalFilename());

        return postRepo.save(post);
    }

    @Transactional(readOnly = true)
    public PostTrabalho buscarPorId(Long id) {
        return postRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Post não encontrado."));
    }

    @Transactional(readOnly = true)
    public List<PostTrabalho> listarPorProfissional(String email) {
        return postRepo.findByProfissionalEmailOrderByDataPublicacaoDesc(email);
    }

    @Transactional(readOnly = true)
    public List<PostTrabalho> listarTodos() {
        return postRepo.findAllByOrderByDataPublicacaoDesc();
    }

    @Transactional(readOnly = true)
    public List<PostTrabalho> listarPorCidade(String cidade) {
        return postRepo.findByCidadeProfissionalIgnoreCaseOrderByDataPublicacaoDesc(cidade);
    }

    @Transactional
    public PostTrabalho toggleCurtida(Long postId, String emailCliente) {
        PostTrabalho post = postRepo.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post não encontrado."));

        if (post.clienteJaCurtiu(emailCliente)) {
            post.removerCurtida(emailCliente);
        } else {
            post.adicionarCurtida(emailCliente);
        }

        return postRepo.save(post);
    }

    @Transactional
    public ComentarioPost adicionarComentario(Long postId, Map<String, String> dados) {
        PostTrabalho post = postRepo.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post não encontrado."));

        String texto = dados.get("texto");
        if (texto == null || texto.isBlank()) {
            throw new RuntimeException("O comentário não pode ser vazio.");
        }

        ComentarioPost comentario = new ComentarioPost();
        comentario.setPostTrabalho(post);
        comentario.setAutorNome(dados.get("autorNome"));
        comentario.setAutorEmail(dados.get("autorEmail"));
        comentario.setTexto(texto.trim());

        return comentarioRepo.save(comentario);
    }

    @Transactional(readOnly = true)
    public List<ComentarioPost> listarComentarios(Long postId) {
        return comentarioRepo.findByPostTrabalhoIdOrderByDataComentarioAsc(postId);
    }

    // ✅ NOVO: comentários de um cliente que já receberam resposta (para notificação)
    @Transactional(readOnly = true)
    public List<ComentarioPost> listarComentariosRespondidos(String emailCliente) {
        return comentarioRepo
                .findByAutorEmailIgnoreCaseAndRespostaProfissionalIsNotNullOrderByDataRespostaDesc(emailCliente);
    }

    // ════════════════════════════════════════════════════════════════════
    //  ✅ NOVO: INTERAÇÕES DO PROFISSIONAL COM OS COMENTÁRIOS
    // ════════════════════════════════════════════════════════════════════

    // Profissional dono do post curte / descurte um comentário do cliente
    @Transactional
    public ComentarioPost toggleCurtidaComentario(Long comentarioId, String emailProfissional) {
        ComentarioPost comentario = comentarioRepo.findById(comentarioId)
                .orElseThrow(() -> new RuntimeException("Comentário não encontrado."));

        validarDonoDoPost(comentario, emailProfissional);

        comentario.setCurtidoPeloProfissional(!comentario.isCurtidoPeloProfissional());
        return comentarioRepo.save(comentario);
    }

    // Profissional dono do post responde a um comentário do cliente
    @Transactional
    public ComentarioPost responderComentario(Long comentarioId, String emailProfissional,
                                              String nomeProfissional, String texto) {
        ComentarioPost comentario = comentarioRepo.findById(comentarioId)
                .orElseThrow(() -> new RuntimeException("Comentário não encontrado."));

        validarDonoDoPost(comentario, emailProfissional);

        if (texto == null || texto.isBlank()) {
            throw new RuntimeException("A resposta não pode ser vazia.");
        }

        comentario.setRespostaProfissional(texto.trim());
        comentario.setRespostaProfissionalNome(nomeProfissional);
        comentario.setDataResposta(LocalDateTime.now());
        return comentarioRepo.save(comentario);
    }

    // Profissional remove a própria resposta
    @Transactional
    public ComentarioPost removerRespostaComentario(Long comentarioId, String emailProfissional) {
        ComentarioPost comentario = comentarioRepo.findById(comentarioId)
                .orElseThrow(() -> new RuntimeException("Comentário não encontrado."));

        validarDonoDoPost(comentario, emailProfissional);

        comentario.setRespostaProfissional(null);
        comentario.setRespostaProfissionalNome(null);
        comentario.setDataResposta(null);
        return comentarioRepo.save(comentario);
    }

    // ✅ Garante que SOMENTE o profissional dono do post interaja com os comentários
    private void validarDonoDoPost(ComentarioPost comentario, String emailProfissional) {
        if (emailProfissional == null
                || comentario.getPostTrabalho() == null
                || comentario.getPostTrabalho().getProfissionalEmail() == null
                || !comentario.getPostTrabalho().getProfissionalEmail()
                        .equalsIgnoreCase(emailProfissional)) {
            throw new RuntimeException("Apenas o autor do post pode interagir com os comentários.");
        }
    }

    @Transactional
    public void excluirPost(Long postId, String emailSolicitante) {
        PostTrabalho post = postRepo.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post não encontrado."));

        if (!post.getProfissionalEmail().equalsIgnoreCase(emailSolicitante)) {
            throw new RuntimeException("Você não tem permissão para excluir este post.");
        }

        postRepo.delete(post);
    }

    // ✅ Atualiza o avatar nos posts quando o profissional troca a foto de perfil
    @Transactional
    public void atualizarFotoPerfilNoPosts(String email, String novaFoto) {
        List<PostTrabalho> posts = postRepo.findByProfissionalEmailOrderByDataPublicacaoDesc(email);
        for (PostTrabalho p : posts) {
            p.setProfissionalFoto(novaFoto);
            postRepo.save(p);
        }
    }
}