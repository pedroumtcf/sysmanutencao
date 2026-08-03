package br.com.sysmanutencao.controller;

import br.com.sysmanutencao.model.Anuncio;
import br.com.sysmanutencao.service.AdminService;
import br.com.sysmanutencao.service.AnuncioService;
import br.com.sysmanutencao.service.RegistroAcessoService;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final RegistroAcessoService registroAcessoService;
    private final AnuncioService anuncioService;

    public AdminController(AdminService adminService,
                          RegistroAcessoService registroAcessoService,
                          AnuncioService anuncioService) {
        this.adminService          = adminService;
        this.registroAcessoService = registroAcessoService;
        this.anuncioService        = anuncioService;
    }

    // ── ACESSOS ──
    @GetMapping("/acessos")
    public ResponseEntity<?> acessos() {
        return ResponseEntity.ok(registroAcessoService.listarTodos());
    }

    // ── USUÁRIOS ──
    @GetMapping("/usuarios")
    public ResponseEntity<?> usuarios() {
        return ResponseEntity.ok(adminService.listarUsuarios());
    }

    @PutMapping("/usuarios/{id}/bloqueio")
    public ResponseEntity<?> bloqueio(@PathVariable Long id,
                                      @RequestBody Map<String, Boolean> body) {
        try {
            boolean bloquear = Boolean.TRUE.equals(body.get("bloquear"));
            return ResponseEntity.ok(adminService.definirBloqueio(id, bloquear));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/usuarios/{id}")
    public ResponseEntity<?> excluirUsuario(@PathVariable Long id) {
        try {
            adminService.excluirUsuario(id);
            return ResponseEntity.ok("Usuário excluído com sucesso.");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ── CONVERSAS / MENSAGENS ──
    @GetMapping("/mensagens")
    public ResponseEntity<?> mensagens() {
        return ResponseEntity.ok(adminService.listarTodasMensagens());
    }

    @GetMapping("/conversa")
    public ResponseEntity<?> conversa(@RequestParam String email1,
                                      @RequestParam String email2) {
        return ResponseEntity.ok(adminService.listarConversa(email1, email2));
    }

    @DeleteMapping("/mensagens/{id}")
    public ResponseEntity<?> excluirMensagem(@PathVariable Long id) {
        try {
            adminService.excluirMensagem(id);
            return ResponseEntity.ok("Mensagem excluída.");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/conversa")
    public ResponseEntity<?> excluirConversa(@RequestParam String email1,
                                             @RequestParam String email2) {
        try {
            int qtd = adminService.excluirConversa(email1, email2);
            return ResponseEntity.ok("Conversa excluída (" + qtd + " mensagens).");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ── POSTS / COMENTÁRIOS ──
    @GetMapping("/posts")
    public ResponseEntity<?> posts() {
        return ResponseEntity.ok(adminService.listarTodosPosts());
    }

    @DeleteMapping("/posts/{id}")
    public ResponseEntity<?> excluirPost(@PathVariable Long id) {
        try {
            adminService.excluirPost(id);
            return ResponseEntity.ok("Post excluído.");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/comentarios/{id}")
    public ResponseEntity<?> excluirComentario(@PathVariable Long id) {
        try {
            adminService.excluirComentario(id);
            return ResponseEntity.ok("Comentário excluído.");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ── ANÚNCIOS (gerenciamento) ──
    @GetMapping("/anuncios")
    public ResponseEntity<?> listarAnuncios() {
        return ResponseEntity.ok(anuncioService.listarTodos());
    }

    @PostMapping("/anuncios")
    public ResponseEntity<?> criarAnuncio(
            @RequestParam("titulo") String titulo,
            @RequestParam(value = "linkDestino", required = false) String linkDestino,
            @RequestParam("posicao") String posicao,
            @RequestParam("publicoAlvo") String publicoAlvo,
            @RequestParam("imagem") MultipartFile imagem) {
        try {
            Anuncio a = anuncioService.criar(titulo, linkDestino, posicao, publicoAlvo, imagem);
            return ResponseEntity.ok(a);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Erro ao processar a imagem do anúncio.");
        }
    }

    @PutMapping("/anuncios/{id}/ativo")
    public ResponseEntity<?> alternarAnuncio(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(anuncioService.alternarAtivo(id));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/anuncios/{id}")
    public ResponseEntity<?> excluirAnuncio(@PathVariable Long id) {
        try {
            anuncioService.excluir(id);
            return ResponseEntity.ok("Anúncio excluído.");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}