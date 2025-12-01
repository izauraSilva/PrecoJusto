package com.br.granja.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.br.granja.repository.PatoRelatorioExcelProjection;
import com.br.granja.repository.PatoRepository;

@Service
public class PatoRelatorioExcelService {

	private final PatoRepository patoRepository;

    public PatoRelatorioExcelService(PatoRepository patoRepository) {
        this.patoRepository = patoRepository;
    }

    public List<PatoRelatorioExcelProjection> getRelatorio(LocalDateTime dataInicio, LocalDateTime dataFim) {
        return patoRepository.gerarRelatorioExcelComPeriodo(dataInicio, dataFim);
    }
    
}
