package com.br.granja.api.controller;

import javax.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.br.granja.api.dto.PatoRequestDTO;
import com.br.granja.api.dto.PatoResponseDTO;
import com.br.granja.service.PatoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("api/v1/patos")
@RequiredArgsConstructor
public class PatoController {

	private final PatoService patoService;

    @PostMapping
    public ResponseEntity<PatoResponseDTO> cadastrarPatos(@Valid @RequestBody PatoRequestDTO request) {
        return ResponseEntity.ok(patoService.cadastrarPatos(request));
    }
  
}
