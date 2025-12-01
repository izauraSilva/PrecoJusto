package com.br.granja.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.br.granja.repository.VendedorRankingProjection;
import com.br.granja.repository.VendedorRankingRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VendedorRankingService {

    private final VendedorRankingRepository repository;

    public List<VendedorRankingProjection> gerarRanking(
            LocalDateTime dataInicio,
            LocalDateTime dataFim,
            String ordenacao) {

        if (!"VALOR".equalsIgnoreCase(ordenacao) && 
            !"QUANTIDADE".equalsIgnoreCase(ordenacao)) {
            ordenacao = "QUANTIDADE"; 
        }

        return repository.gerarRanking(
                dataInicio,
                dataFim, 
                ordenacao.toUpperCase()
        );
    }
}
