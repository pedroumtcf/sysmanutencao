package br.com.sysmanutencao.controller;

import br.com.sysmanutencao.dto.UsuarioResponseDTO;
import br.com.sysmanutencao.model.Usuario;
import br.com.sysmanutencao.security.JwtUtil;
import br.com.sysmanutencao.service.RegistroAcessoService;
import br.com.sysmanutencao.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioService usuarioService;
    private final JwtUtil jwtUtil;
    private final RegistroAcessoService registroAcessoService;

    public AuthController(UsuarioService usuarioService,
                          JwtUtil jwtUtil,
                          RegistroAcessoService registroAcessoService) {
        this.usuarioService        = usuarioService;
        this.jwtUtil               = jwtUtil;
        this.registroAcessoService = registroAcessoService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> dados,
                                   HttpServletRequest request) {
        try {
            Usuario usuario = usuarioService.login(
                    dados.get("email"),
                    dados.get("senha"),
                    dados.get("tipoUsuario")
            );

            // ✅ Registra o acesso (quem, de onde, dispositivo) — não bloqueia o login se falhar
            registroAcessoService.registrar(usuario, request);

            String token = jwtUtil.gerarToken(usuario.getEmail(), usuario.getTipoUsuario());

            return ResponseEntity.ok(Map.of(
                "token", token,
                "usuario", new UsuarioResponseDTO(usuario)
            ));

        } catch (RuntimeException erro) {
            return ResponseEntity.badRequest().body(erro.getMessage());
        }
    }
}