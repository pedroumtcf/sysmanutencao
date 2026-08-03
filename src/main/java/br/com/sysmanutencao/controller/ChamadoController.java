package br.com.sysmanutencao.controller;

import br.com.sysmanutencao.model.Chamado;
import br.com.sysmanutencao.service.ChamadoService;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/chamados")
// ✅ @CrossOrigin("*") removido
public class ChamadoController {

    private final ChamadoService chamadoService;

    public ChamadoController(ChamadoService chamadoService) {
        this.chamadoService = chamadoService;
    }

    @PostMapping
    public ResponseEntity<?> abrir(@RequestBody Chamado chamado) {
        try {
            return ResponseEntity.ok(chamadoService.abrir(chamado));
        } catch (RuntimeException erro) {
            return ResponseEntity.badRequest().body(erro.getMessage());
        }
    }

    @PostMapping("/{id}/foto")
    public ResponseEntity<?> uploadFoto(
            @PathVariable Long id,
            @RequestParam("foto") MultipartFile foto) {
        try {
            return ResponseEntity.ok(chamadoService.salvarFoto(id, foto));
        } catch (RuntimeException erro) {
            return ResponseEntity.badRequest().body(erro.getMessage());
        } catch (Exception erro) {
            return ResponseEntity.internalServerError().body("Erro ao processar imagem.");
        }
    }

    @GetMapping
    public List<Chamado> listarTodos() {
        return chamadoService.listarTodos();
    }

    @GetMapping("/cliente/{email}")
    public List<Chamado> listarPorCliente(@PathVariable String email) {
        return chamadoService.listarPorCliente(email);
    }
    
    @GetMapping("/cidade/{cidade}")
public List<Chamado> listarPorCidade(@PathVariable String cidade) {
    return chamadoService.listarPorCidade(cidade);
}

    @PutMapping("/{id}/status")
    public ResponseEntity<?> atualizarStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> dados) {
        try {
            return ResponseEntity.ok(chamadoService.atualizarStatus(id, dados));
        } catch (RuntimeException erro) {
            return ResponseEntity.badRequest().body(erro.getMessage());
        }
    }
}