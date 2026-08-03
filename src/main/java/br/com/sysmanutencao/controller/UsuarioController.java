package br.com.sysmanutencao.controller;

import br.com.sysmanutencao.dto.UsuarioResponseDTO;
import br.com.sysmanutencao.model.Usuario;
import br.com.sysmanutencao.repository.UsuarioRepository;
import br.com.sysmanutencao.service.UsuarioService;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import br.com.sysmanutencao.dto.PerfilPublicoDTO;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;

    public UsuarioController(UsuarioService usuarioService,
                             UsuarioRepository usuarioRepository) {
        this.usuarioService    = usuarioService;
        this.usuarioRepository = usuarioRepository;
    }
    
    // ✅ NOVO: perfil público de OUTRO usuário (clique na foto/nome no feed)
    // Usa @RequestParam (e não @PathVariable) porque e-mail contém ponto,
    // o que pode ser interpretado como extensão de arquivo na URL.
    @GetMapping("/perfil-publico")
    public ResponseEntity<?> perfilPublico(@RequestParam String email) {
        try {
            PerfilPublicoDTO perfil = usuarioService.buscarPerfilPublico(email);
            return ResponseEntity.ok(perfil);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody Usuario usuario) {
        try {
            Usuario salvo = usuarioService.cadastrar(usuario);
            return ResponseEntity.ok(new UsuarioResponseDTO(salvo));
        } catch (RuntimeException erro) {
            return ResponseEntity.badRequest().body(erro.getMessage());
        }
    }

    @GetMapping("/contatos")
    public ResponseEntity<?> contatos(
            @RequestParam String cidade,
            @RequestParam String tipo) {
        if (cidade == null || cidade.isBlank() || tipo == null || tipo.isBlank())
            return ResponseEntity.badRequest().body("Parâmetros cidade e tipo são obrigatórios.");

        List<UsuarioResponseDTO> contatos = usuarioRepository
                .findByCidadeIgnoreCaseAndTipoUsuarioIgnoreCase(cidade.trim(), tipo.trim())
                .stream()
                .map(UsuarioResponseDTO::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(contatos);
    }

    // ✅ Dados do usuário logado
    @GetMapping("/me")
    public ResponseEntity<?> meuPerfil(Principal principal) {
        try {
            return ResponseEntity.ok(usuarioService.buscarPorEmail(principal.getName()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ✅ Atualiza perfil
    @PutMapping("/perfil")
    public ResponseEntity<?> atualizarPerfil(
            Principal principal,
            @RequestBody Map<String, String> dados) {
        try {
            return ResponseEntity.ok(usuarioService.atualizarPerfil(principal.getName(), dados));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ✅ Sincroniza foto em posts (profissional) ou chamados (cliente)
    @PostMapping("/sincronizar-foto")
    public ResponseEntity<?> sincronizarFoto(Principal principal) {
        try {
            Usuario u = usuarioRepository.findByEmail(principal.getName());
            if (u == null)
                return ResponseEntity.badRequest().body("Usuário não encontrado.");

            if ("profissional".equalsIgnoreCase(u.getTipoUsuario())) {
                usuarioService.sincronizarFotoNoPosts(u.getEmail(), u.getFotoPerfil());
            } else if ("cliente".equalsIgnoreCase(u.getTipoUsuario())) {
                usuarioService.sincronizarFotoNosChamados(u.getEmail(), u.getFotoPerfil());
            }

            return ResponseEntity.ok("Foto sincronizada com sucesso.");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}