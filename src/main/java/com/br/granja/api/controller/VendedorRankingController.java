package com.br.granja.api.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.br.granja.repository.VendedorRankingProjection;
import com.br.granja.service.VendedorRankingService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/ranking/vendedores")
@RequiredArgsConstructor
public class VendedorRankingController {

    private final VendedorRankingService service;

    @GetMapping
    public ResponseEntity<List<VendedorRankingProjection>> listarRanking(
            @RequestParam(required = true) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataInicio,
            @RequestParam(required = true) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataFim,
            @RequestParam(defaultValue = "QUANTIDADE") String ordenacao
    ) {
        List<VendedorRankingProjection> ranking =
                service.gerarRanking(dataInicio, dataFim, ordenacao);
        return ResponseEntity.ok(ranking);
    }
}


