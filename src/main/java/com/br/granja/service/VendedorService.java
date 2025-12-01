package com.br.granja.service;

import com.br.granja.api.dto.VendedorRequestDTO;
import com.br.granja.api.dto.VendedorResponseDTO;

import com.br.granja.domain.Vendedor;
import com.br.granja.exception.BusinessException;
import com.br.granja.repository.VendaRepository;
import com.br.granja.repository.VendedorRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class VendedorService {

	 private final VendedorRepository vendedorRepository;
	 private final VendaRepository vendaRepository;
	
	 public VendedorService(VendedorRepository vendedorRepository, VendaRepository vendaRepository) {
	     this.vendedorRepository = vendedorRepository;
	     this.vendaRepository = vendaRepository;
	 }
	
	 @Transactional
	 public VendedorResponseDTO criar(VendedorRequestDTO req) {
	     String cpf = req.getCpf().replaceAll("\\D","");
	     if (vendedorRepository.existsByCpf(cpf)) {
	         throw new BusinessException("Já existe vendedor cadastrado com o CPF informado.");
	     }
	     if (vendedorRepository.existsByMatricula(req.getMatricula())) {
	         throw new BusinessException("Já existe vendedor cadastrado com a matrícula informada.");
	     }
	     Vendedor v = new Vendedor();
	     v.setCpf(cpf);
	     v.setNome(req.getNome());
	     v.setMatricula(req.getMatricula());
	     Vendedor salvo = vendedorRepository.save(v);
	     return mapToResponse(salvo);
	 }
	
	 @Transactional(readOnly = true)
	 public VendedorResponseDTO buscarPorId(Long id) {
	     Vendedor v = vendedorRepository.findById(id)
	             .orElseThrow(() -> new BusinessException("Vendedor não encontrado"));
	     return mapToResponse(v);
	 }
	
	 @Transactional(readOnly = true)
	 public List<VendedorResponseDTO> listarTodos() {
	     return vendedorRepository.findAll()
	             .stream()
	             .map(this::mapToResponse)
	             .collect(Collectors.toList());
	 }
	
	 @Transactional
	 public VendedorResponseDTO atualizar(Long id, VendedorRequestDTO req) {
	     Vendedor v = vendedorRepository.findById(id)
	             .orElseThrow(() -> new BusinessException("Vendedor não encontrado"));
	
	     String cpf = req.getCpf().replaceAll("\\D", "");
	     if (!v.getCpf().equals(cpf) && vendedorRepository.existsByCpf(cpf)) {
	         throw new BusinessException("Outro vendedor já possui o CPF informado.");
	     }
	     if (!v.getMatricula().equals(req.getMatricula()) && vendedorRepository.existsByMatricula(req.getMatricula())) {
	         throw new BusinessException("Outra matrícula já está em uso.");
	     }
	
	     v.setCpf(cpf);
	     v.setNome(req.getNome());
	     v.setMatricula(req.getMatricula());
	     return mapToResponse(vendedorRepository.save(v));
	 }
	
	 @Transactional
	 public void excluir(Long id) {
		 
	     if (!vendedorRepository.existsById(id)) {
	         throw new BusinessException("Vendedor não encontrado");
	     }
	     
	     if (vendaRepository.existsByVendedorId(id)) {
	         throw new BusinessException("Não é permitido excluir vendedor que já realizou vendas.");
	     }
	     vendedorRepository.deleteById(id);
	 }
	
	 private VendedorResponseDTO mapToResponse(Vendedor v) {
	     return new VendedorResponseDTO(v.getId(), v.getCpf(), v.getNome(), v.getMatricula(), v.getCriadoEm());
	 }
	 
}

