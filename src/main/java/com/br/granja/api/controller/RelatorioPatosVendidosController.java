package com.br.granja.api.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.br.granja.repository.VendaPatoRelatorioProjection;
import com.br.granja.repository.VendaPatoRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/relatorios/patos-vendidos")
@RequiredArgsConstructor
public class RelatorioPatosVendidosController {

    private final VendaPatoRepository repository;

    @GetMapping
    public ResponseEntity<List<VendaPatoRelatorioProjection>> listarRelatorio() {
        var relatorio = repository.gerarRelatorio();
        return ResponseEntity.ok(relatorio);
    }
}
