package br.com.sysmanutencao.controller;

import br.com.sysmanutencao.service.AnuncioService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Leitura dos anúncios ativos, consumida pelos dashboards (qualquer usuário logado).
 * O gerenciamento fica em /api/admin/anuncios (ROLE_ADMIN).
 */
@RestController
@RequestMapping("/api/anuncios")
public class AnuncioController {

    private final AnuncioService anuncioService;

    public AnuncioController(AnuncioService anuncioService) {
        this.anuncioService = anuncioService;
    }

    @GetMapping("/ativos")
    public ResponseEntity<?> ativos(@RequestParam String posicao,
                                    @RequestParam String publico) {
        return ResponseEntity.ok(anuncioService.listarAtivos(posicao, publico));
    }
}