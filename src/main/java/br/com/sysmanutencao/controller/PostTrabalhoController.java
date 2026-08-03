package br.com.sysmanutencao.controller;

import br.com.sysmanutencao.model.ComentarioPost;
import br.com.sysmanutencao.model.PostTrabalho;
import br.com.sysmanutencao.service.PostTrabalhoService;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/posts")
// ✅ @CrossOrigin("*") removido
public class PostTrabalhoController {

    private final PostTrabalhoService service;

    public PostTrabalhoController(PostTrabalhoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<?> criar(@RequestBody PostTrabalho post) {
        try {
            return ResponseEntity.ok(service.criarPost(post));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/foto")
    public ResponseEntity<?> uploadFoto(
            @PathVariable Long id,
            @RequestParam("foto") MultipartFile foto) {
        try {
            return ResponseEntity.ok(service.salvarFoto(id, foto));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Erro ao processar imagem.");
        }
    }

    @GetMapping("/profissional/{email}")
    public List<PostTrabalho> feedProfissional(@PathVariable String email) {
        return service.listarPorProfissional(email);
    }

    @GetMapping
    public List<PostTrabalho> feedCliente() {
        return service.listarTodos();
    }

    @GetMapping("/cidade/{cidade}")
    public List<PostTrabalho> feedPorCidade(@PathVariable String cidade) {
        return service.listarPorCidade(cidade);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscar(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(service.buscarPorId(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{id}/curtir")
    public ResponseEntity<?> curtir(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        try {
            PostTrabalho post = service.toggleCurtida(id, body.get("emailCliente"));
            return ResponseEntity.ok(Map.of(
                "id", post.getId(),
                "totalCurtidas", post.totalCurtidas(),
                "curtidas", post.getCurtidas() != null ? post.getCurtidas() : ""
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/comentarios")
    public ResponseEntity<?> comentar(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        try {
            return ResponseEntity.ok(service.adicionarComentario(id, body));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{id}/comentarios")
    public List<ComentarioPost> listarComentarios(@PathVariable Long id) {
        return service.listarComentarios(id);
    }

    // ✅ NOVO: comentários do cliente que já receberam resposta do profissional
    // (consumido pelo monitor de notificações no script.js)
    @GetMapping("/comentarios/respondidos")
    public List<ComentarioPost> comentariosRespondidos(@RequestParam String email) {
        return service.listarComentariosRespondidos(email);
    }

    // ════════════════════════════════════════════════════════════════════
    //  ✅ NOVO: INTERAÇÕES DO PROFISSIONAL COM OS COMENTÁRIOS
    // ════════════════════════════════════════════════════════════════════

    // Profissional curte / descurte um comentário do seu post
    @PostMapping("/comentarios/{comentarioId}/curtir")
    public ResponseEntity<?> curtirComentario(
            @PathVariable Long comentarioId,
            @RequestBody Map<String, String> body) {
        try {
            ComentarioPost c = service.toggleCurtidaComentario(
                    comentarioId, body.get("emailProfissional"));
            return ResponseEntity.ok(Map.of(
                "id", c.getId(),
                "curtidoPeloProfissional", c.isCurtidoPeloProfissional()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Profissional responde a um comentário do seu post
    @PostMapping("/comentarios/{comentarioId}/responder")
    public ResponseEntity<?> responderComentario(
            @PathVariable Long comentarioId,
            @RequestBody Map<String, String> body) {
        try {
            return ResponseEntity.ok(service.responderComentario(
                comentarioId,
                body.get("emailProfissional"),
                body.get("nomeProfissional"),
                body.get("texto")
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Profissional remove a própria resposta
    @DeleteMapping("/comentarios/{comentarioId}/resposta")
    public ResponseEntity<?> removerResposta(
            @PathVariable Long comentarioId,
            @RequestBody Map<String, String> body) {
        try {
            return ResponseEntity.ok(service.removerRespostaComentario(
                comentarioId, body.get("emailProfissional")));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluir(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        try {
            service.excluirPost(id, body.get("emailProfissional"));
            return ResponseEntity.ok("Post excluído com sucesso.");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}