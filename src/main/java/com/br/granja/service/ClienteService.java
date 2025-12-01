package com.br.granja.service;

import org.springframework.stereotype.Service;

import com.br.granja.api.dto.ClienteRequestDTO;
import com.br.granja.api.dto.ClienteResponseDTO;
import com.br.granja.domain.Cliente;
import com.br.granja.exception.ConflictException;
import com.br.granja.exception.NotFoundException;
import com.br.granja.repository.ClienteRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteResponseDTO cadastrarCliente(ClienteRequestDTO request) {
        clienteRepository.findByNomeIgnoreCase(request.getNome())
                .ifPresent(c -> {
                    throw new ConflictException("Cliente com nome '" + request.getNome() + "' já existe.");
                });

        Cliente cliente = Cliente.builder()
                .nome(request.getNome())
                .elegivelDesconto(request.isElegivelDesconto())
                .build();

        Cliente salvo = clienteRepository.save(cliente);

        return mapToResponse(salvo);
    }

    public ClienteResponseDTO buscarPorId(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Cliente com ID " + id + " não encontrado."));
        return mapToResponse(cliente);
    }
  
    private ClienteResponseDTO mapToResponse(Cliente cliente) {
        return ClienteResponseDTO.builder()
                .id(cliente.getId())
                .nome(cliente.getNome())
                .elegivelDesconto(cliente.isElegivelDesconto())
                .build();
    }
}
