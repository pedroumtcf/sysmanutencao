package br.com.sysmanutencao.service;

import br.com.sysmanutencao.dto.UsuarioResponseDTO;
import br.com.sysmanutencao.model.Chamado;
import br.com.sysmanutencao.model.PostTrabalho;
import br.com.sysmanutencao.model.Usuario;
import br.com.sysmanutencao.repository.ChamadoRepository;
import br.com.sysmanutencao.repository.PostTrabalhoRepository;
import br.com.sysmanutencao.repository.UsuarioRepository;
import br.com.sysmanutencao.security.LoginAttemptService;
import java.util.List;
import java.util.Map;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.com.sysmanutencao.dto.PerfilPublicoDTO;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final LoginAttemptService loginAttemptService;
    private final PostTrabalhoRepository postTrabalhoRepository;
    private final ChamadoRepository chamadoRepository;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          PasswordEncoder passwordEncoder,
                          LoginAttemptService loginAttemptService,
                          PostTrabalhoRepository postTrabalhoRepository,
                          ChamadoRepository chamadoRepository) {
        this.usuarioRepository      = usuarioRepository;
        this.passwordEncoder        = passwordEncoder;
        this.loginAttemptService    = loginAttemptService;
        this.postTrabalhoRepository = postTrabalhoRepository;
        this.chamadoRepository      = chamadoRepository;
    }

    public Usuario cadastrar(Usuario usuario) {
        if (usuario.getNome() == null || usuario.getNome().isBlank())
            throw new RuntimeException("Nome é obrigatório.");
        if (usuario.getEmail() == null || usuario.getEmail().isBlank())
            throw new RuntimeException("E-mail é obrigatório.");
        if (usuario.getSenha() == null || usuario.getSenha().length() < 6)
            throw new RuntimeException("A senha deve ter pelo menos 6 caracteres.");
        if (usuario.getTipoUsuario() == null || usuario.getTipoUsuario().isBlank())
            throw new RuntimeException("Tipo de usuário é obrigatório.");

        if (usuarioRepository.findByEmail(usuario.getEmail()) != null)
            throw new RuntimeException("Já existe usuário com este e-mail.");

        usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
        return usuarioRepository.save(usuario);
    }

    public Usuario login(String email, String senha, String tipoUsuario) {
        if (loginAttemptService.estaBloqueado(email))
            throw new RuntimeException("Conta temporariamente bloqueada. Tente novamente em 5 minutos.");

        Usuario usuario = usuarioRepository.findByEmail(email);

        if (usuario == null || !passwordEncoder.matches(senha, usuario.getSenha())) {
            loginAttemptService.registrarFalha(email != null ? email : "desconhecido");
            throw new RuntimeException("Credenciais inválidas.");
        }

        // ✅ Usuário bloqueado pelo administrador não pode entrar
        if (Boolean.TRUE.equals(usuario.getBloqueado())) {
            throw new RuntimeException("Sua conta foi bloqueada. Entre em contato com o suporte.");
        }

        if (!usuario.getTipoUsuario().equals(tipoUsuario)) {
            loginAttemptService.registrarFalha(email);
            throw new RuntimeException("Tipo de usuário inválido.");
        }

        loginAttemptService.registrarSucesso(email);
        return usuario;
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public UsuarioResponseDTO buscarPorEmail(String email) {
        Usuario u = usuarioRepository.findByEmail(email);
        if (u == null) throw new RuntimeException("Usuário não encontrado.");
        return new UsuarioResponseDTO(u);
    }

    @Transactional
    public UsuarioResponseDTO atualizarPerfil(String email, Map<String, String> dados) {
        Usuario usuario = usuarioRepository.findByEmail(email);
        if (usuario == null) throw new RuntimeException("Usuário não encontrado.");

        if (dados.containsKey("nome") && !dados.get("nome").isBlank())
            usuario.setNome(dados.get("nome").trim());

        if (dados.containsKey("telefone"))
            usuario.setTelefone(dados.get("telefone").trim());

        if (dados.containsKey("endereco"))
            usuario.setEndereco(dados.get("endereco").trim());

        if (dados.containsKey("cidade") && !dados.get("cidade").isBlank())
            usuario.setCidade(dados.get("cidade").trim());

        if (dados.containsKey("fotoPerfil")) {
            String novaFoto = dados.get("fotoPerfil");
            usuario.setFotoPerfil(novaFoto);

            if ("profissional".equalsIgnoreCase(usuario.getTipoUsuario())) {
                sincronizarFotoNoPosts(email, novaFoto);
            }
            if ("cliente".equalsIgnoreCase(usuario.getTipoUsuario())) {
                sincronizarFotoNosChamados(email, novaFoto);
            }
        }

        usuarioRepository.save(usuario);
        return new UsuarioResponseDTO(usuario);
    }
    // ════════════════════════════════════════════════════════════════════
    //  ✅ NOVO: PERFIL PÚBLICO DE OUTRO USUÁRIO
    // ════════════════════════════════════════════════════════════════════
    @Transactional(readOnly = true)
    public PerfilPublicoDTO buscarPerfilPublico(String email) {
        if (email == null || email.isBlank())
            throw new RuntimeException("E-mail é obrigatório.");

        Usuario usuario = usuarioRepository.findByEmail(email.trim());
        if (usuario == null)
            throw new RuntimeException("Usuário não encontrado.");

        List<PostTrabalho> posts    = List.of();
        List<Chamado>      chamados = List.of();

        if ("profissional".equalsIgnoreCase(usuario.getTipoUsuario())) {
            posts = postTrabalhoRepository
                    .findByProfissionalEmailOrderByDataPublicacaoDesc(usuario.getEmail());
        } else if ("cliente".equalsIgnoreCase(usuario.getTipoUsuario())) {
            chamados = chamadoRepository
                    .findByClienteEmailIgnoreCaseOrderByDataAberturaDesc(usuario.getEmail());
        }

        return new PerfilPublicoDTO(usuario, posts, chamados);
    }

    @Transactional
    
    
    public void sincronizarFotoNoPosts(String email, String novaFoto) {
        List<PostTrabalho> posts =
            postTrabalhoRepository.findByProfissionalEmailOrderByDataPublicacaoDesc(email);
        for (PostTrabalho p : posts) {
            p.setProfissionalFoto(novaFoto);
        }
    }

    @Transactional
    public void sincronizarFotoNosChamados(String email, String novaFoto) {
        List<Chamado> chamados = chamadoRepository.findByClienteEmail(email);
        for (Chamado c : chamados) {
            c.setClienteFoto(novaFoto);
        }
    }
}