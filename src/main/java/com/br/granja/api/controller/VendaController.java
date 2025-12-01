package com.br.granja.api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.br.granja.api.dto.VendaRequestDTO;
import com.br.granja.api.dto.VendaResponseDTO;
import com.br.granja.service.VendaService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/vendas")
@RequiredArgsConstructor
public class VendaController {

    private final VendaService vendaService;

    @PostMapping
    public ResponseEntity<VendaResponseDTO> registrar(@RequestBody VendaRequestDTO request) {
        return ResponseEntity.ok(vendaService.registrarVenda(request));
    }
       
    /*@GetMapping
    public ResponseEntity<List<VendaVendedorProjection>> listarVendas(
            @RequestParam(required = false) Long vendedorId,
            @RequestParam(required = false) String dataInicio,
            @RequestParam(required = false) String dataFim
    ) {
        LocalDateTime inicio = (dataInicio != null) ? LocalDateTime.parse(dataInicio) : null;
        LocalDateTime fim = (dataFim != null) ? LocalDateTime.parse(dataFim) : null;

        return ResponseEntity.ok(vendaService.listarVendas(vendedorId, inicio, fim));
    }*/
}

