package com.br.granja.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.br.granja.api.dto.PatoRequestDTO;
import com.br.granja.api.dto.PatoResponseDTO;
import com.br.granja.domain.Pato;
import com.br.granja.repository.PatoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PatoService {

    private final PatoRepository patoRepository;

    @Transactional
    public PatoResponseDTO cadastrarPatos(PatoRequestDTO request) {
        Pato pato = salvarPatos(request, null);
        return mapToResponse(pato);
    }

    private Pato salvarPatos(PatoRequestDTO dto, Pato mae) {
       
    	Pato pato = Pato.builder()
                .nome(dto.getNome())
                .mae(mae)                
                .filhos(new ArrayList<>())
                .build();

        patoRepository.save(pato);

        if (dto.getFilhos() != null) {
            for (PatoRequestDTO filhoDto : dto.getFilhos()) {
                Pato filho = salvarPatos(filhoDto, pato);
                pato.getFilhos().add(filho);
            }
        }

        return pato;
    }

    private PatoResponseDTO mapToResponse(Pato pato) {
        
    	List<PatoResponseDTO> filhos = new ArrayList<>();
        
    	if (pato.getFilhos() != null) {
            for (Pato f : pato.getFilhos()) {
                filhos.add(mapToResponse(f));
            }
        }
        
    	return PatoResponseDTO.builder()
                .id(pato.getId())
                .nome(pato.getNome())               
                .maeId(pato.getMae() != null ? pato.getMae().getId() : null)
                .filhos(filhos)
                .build();
    }
}
