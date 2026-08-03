package br.com.sysmanutencao.controller;

import br.com.sysmanutencao.model.Mensagem;
import br.com.sysmanutencao.service.MensagemService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mensagens")
// ✅ @CrossOrigin("*") removido
public class MensagemController {

    private final MensagemService mensagemService;

    public MensagemController(MensagemService mensagemService) {
        this.mensagemService = mensagemService;
    }

    @PostMapping
    public ResponseEntity<?> enviar(@RequestBody Mensagem mensagem) {
        try {
            return ResponseEntity.ok(mensagemService.enviar(mensagem));
        } catch (RuntimeException erro) {
            return ResponseEntity.badRequest().body(erro.getMessage());
        }
    }

    @GetMapping("/conversa")
    public List<Mensagem> buscarConversa(
            @RequestParam String email1,
            @RequestParam String email2) {
        return mensagemService.buscarConversa(email1, email2);
    }

    // ✅ Lista as mensagens recebidas por um usuário (sistema de notificações)
    @GetMapping("/recebidas")
    public List<Mensagem> listarRecebidas(@RequestParam String email) {
        return mensagemService.listarRecebidas(email);
    }
}