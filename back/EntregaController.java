// ALTERADA - Parte A: arquivo que já existia, alterado na Parte A (comentários Dx explicam cada correção)
package com.ifpr.backend.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.ifpr.backend.model.Entrega;
import com.ifpr.backend.model.StatusEntrega;
import com.ifpr.backend.security.AuthUsuarioProvider;
import com.ifpr.backend.service.EntregaEventosService;
import com.ifpr.backend.service.EntregaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/entrega")
public class EntregaController {

    @Autowired
    private EntregaService service;

    @Autowired
    private EntregaEventosService eventos;

    @Autowired
    private AuthUsuarioProvider authUsuarioProvider;

    @GetMapping(path = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        return eventos.registrar(authUsuarioProvider.getUsuarioAutenticado().getId());
    }

    @GetMapping
    public ResponseEntity<List<Entrega>> listar() {
        return ResponseEntity.ok(service.listarMinhasEntregas());
    }

    // D7 (item 4): /todas agora exige o perfil ADMIN. Antes qualquer atendente via as entregas de todos.
    @GetMapping("/todas")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<List<Entrega>> listarTodas() {
        return ResponseEntity.ok(service.listarTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Entrega> buscarPorId(@PathVariable("id") Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<Entrega> inserir(@RequestBody @Valid Entrega entrega) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.inserir(entrega));
    }

    @PutMapping
    public ResponseEntity<Entrega> alterar(@RequestBody @Valid Entrega entrega) {
        return ResponseEntity.ok(service.alterar(entrega));
    }

    // D9 (item 5): a regra do fluxo de status saiu daqui e foi para o EntregaService.
    // O controller só recebe a requisição e chama o service; o EntregaRepository foi removido desta classe.
    @PatchMapping("/{id}/status")
    public ResponseEntity<Entrega> alterarStatus(@PathVariable("id") Long id,
            @RequestParam("status") StatusEntrega novoStatus) {
        return ResponseEntity.ok(service.alterarStatus(id, novoStatus));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable("id") Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}
