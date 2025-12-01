package com.br.granja.service;

import com.br.granja.repository.PatoRelatorioExcelProjection;
import com.br.granja.repository.PatoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes Unitários - Relatório Excel do Pato")
class PatoRelatorioExcelServiceTest {

    @Mock
    private PatoRepository patoRepository;

    @InjectMocks
    private PatoRelatorioExcelService excelService;

    @Test
    @DisplayName("Deve retornar a lista da projection quando o repositório retornar dados")
    void deveRetornarRelatorioComPeriodo() {
        
        LocalDateTime inicio = LocalDateTime.of(2025, 11, 1, 0, 0);
        LocalDateTime fim = LocalDateTime.of(2025, 11, 30, 23, 59);

        PatoRelatorioExcelProjection projectionMock = mock(PatoRelatorioExcelProjection.class);
        when(patoRepository.gerarRelatorioExcelComPeriodo(inicio, fim))
                .thenReturn(List.of(projectionMock));

        List<PatoRelatorioExcelProjection> resultado = excelService.getRelatorio(inicio, fim);
        
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(patoRepository, times(1)).gerarRelatorioExcelComPeriodo(inicio, fim);
    }

    @Test
    @DisplayName("Deve retornar lista vazia quando não houver dados no período")
    void deveRetornarListaVaziaQuandoSemDados() {
        
        LocalDateTime inicio = LocalDateTime.now().minusDays(5);
        LocalDateTime fim = LocalDateTime.now();

        when(patoRepository.gerarRelatorioExcelComPeriodo(inicio, fim))
                .thenReturn(List.of());

        List<PatoRelatorioExcelProjection> resultado = excelService.getRelatorio(inicio, fim);
       
        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
        verify(patoRepository, times(1)).gerarRelatorioExcelComPeriodo(inicio, fim);
    }
}
