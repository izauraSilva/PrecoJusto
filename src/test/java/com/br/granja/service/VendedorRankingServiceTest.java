package com.br.granja.service;

import com.br.granja.repository.VendedorRankingProjection;
import com.br.granja.repository.VendedorRankingRepository;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class VendedorRankingServiceTest {

    @Mock
    private VendedorRankingRepository repository;

    @InjectMocks
    private VendedorRankingService service;

    @Test
    void deveGerarRankingComOrdenacaoQuantidadeQuandoEntradaInvalida() {
        // Arrange
        LocalDateTime inicio = LocalDateTime.of(2025, 1, 1, 9, 0);
        LocalDateTime fim = LocalDateTime.of(2025, 1, 1, 17, 0);

        when(repository.gerarRanking(inicio, fim, "QUANTIDADE"))
                .thenReturn(List.of(mock(VendedorRankingProjection.class)));

        // Act
        var response = service.gerarRanking(inicio, fim, "XYZ");

        // Assert
        assertNotNull(response);
        verify(repository, times(1)).gerarRanking(inicio, fim, "QUANTIDADE");
    }

    @Test
    void deveGerarRankingComOrdenacaoValorQuandoInformadoCorretamente() {
        // Arrange
        LocalDateTime inicio = LocalDateTime.now();
        LocalDateTime fim = LocalDateTime.now().plusHours(6);

        when(repository.gerarRanking(inicio, fim, "VALOR"))
                .thenReturn(List.of(mock(VendedorRankingProjection.class)));

        // Act
        var response = service.gerarRanking(inicio, fim, "VALOR");

        // Assert
        assertFalse(response.isEmpty());
        verify(repository).gerarRanking(inicio, fim, "VALOR");
    }

    @Test
    void deveConverterParaMaiusculoNaChamadaAoRepositorio() {
        // Arrange
        LocalDateTime inicio = LocalDateTime.now();
        LocalDateTime fim = LocalDateTime.now();
        String ordenacao = "valor"; // minúsculo proposital

        when(repository.gerarRanking(inicio, fim, "VALOR"))
                .thenReturn(List.of(mock(VendedorRankingProjection.class)));

        // Act
        service.gerarRanking(inicio, fim, ordenacao);

        // Assert
        verify(repository).gerarRanking(inicio, fim, "VALOR");
    }

    @Test
    void deveRetornarPadraoQuantidadeSeNulo() {
        // Arrange
        LocalDateTime inicio = LocalDateTime.now();
        LocalDateTime fim = LocalDateTime.now();

        when(repository.gerarRanking(inicio, fim, "QUANTIDADE"))
                .thenReturn(List.of());

        // Act
        var response = service.gerarRanking(inicio, fim, null);

        // Assert
        assertNotNull(response);
        verify(repository).gerarRanking(inicio, fim, "QUANTIDADE");
    }
}
