package com.br.granja.api.controller;

import com.br.granja.api.dto.VendedorRequestDTO;
import com.br.granja.api.dto.VendedorResponseDTO;
import com.br.granja.service.VendedorService;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/vendedores")
@Validated
public class VendedorController {

	 private final VendedorService service;
	
	 public VendedorController(VendedorService service) {
	     this.service = service;
	 }
	
	 @PostMapping
	 public ResponseEntity<VendedorResponseDTO> criar(@Valid @RequestBody VendedorRequestDTO req) {
	     VendedorResponseDTO criado = service.criar(req);
	     return ResponseEntity.created(URI.create("/api/v1/vendedores/" + criado.getId())).body(criado);
	 }
	
	 @GetMapping("/{id}")
	 public ResponseEntity<VendedorResponseDTO> buscar(@PathVariable Long id) {
	     return ResponseEntity.ok(service.buscarPorId(id));
	 }
	
	 @GetMapping
	 public ResponseEntity<List<VendedorResponseDTO>> listar() {
	     return ResponseEntity.ok(service.listarTodos());
	 }	
	
	 @DeleteMapping("/{id}")
	 public ResponseEntity<Void> excluir(@PathVariable Long id) {
	     service.excluir(id);
	     return ResponseEntity.noContent().build();
	 }
}
