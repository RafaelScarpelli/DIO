// NOVA - Parte B: arquivo criado na Parte B (ocorrências)
package com.ifpr.backend.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ifpr.backend.model.Ocorrencia;
import com.ifpr.backend.service.OcorrenciaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/entrega/{idEntrega}/ocorrencia")
public class OcorrenciaController {

    @Autowired
    private OcorrenciaService service;

    @GetMapping
    public ResponseEntity<List<Ocorrencia>> listar(@PathVariable("idEntrega") Long idEntrega) {
        return ResponseEntity.ok(service.listar(idEntrega));
    }

    @PostMapping
    public ResponseEntity<Ocorrencia> inserir(@PathVariable("idEntrega") Long idEntrega,
            @RequestBody @Valid Ocorrencia ocorrencia) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.inserir(idEntrega, ocorrencia));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Ocorrencia> alterar(@PathVariable("idEntrega") Long idEntrega,
            @PathVariable("id") Long id, @RequestBody @Valid Ocorrencia ocorrencia) {
        return ResponseEntity.ok(service.alterar(idEntrega, id, ocorrencia));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable("idEntrega") Long idEntrega, @PathVariable("id") Long id) {
        service.remover(idEntrega, id);
        return ResponseEntity.noContent().build();
    }
}
