package com.br.granja.service;

import com.br.granja.api.dto.PatoRequestDTO;
import com.br.granja.api.dto.PatoResponseDTO;
import com.br.granja.domain.Pato;
import com.br.granja.repository.PatoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes Unitários - PatoService")
class PatoServiceTest {

    @Mock
    private PatoRepository patoRepository;

    @InjectMocks
    private PatoService patoService;

    @Test
    @DisplayName("Deve cadastrar um pato sem filhos com sucesso")
    void deveCadastrarPatoSemFilhos() {
        
        PatoRequestDTO request = PatoRequestDTO.builder()
                .nome("Pato Mãe")
                .filhos(null)
                .build();

        when(patoRepository.save(any(Pato.class)))
                .thenAnswer(inv -> {
                    Pato p = inv.getArgument(0);
                    p.setId(1L);
                    return p;
                });
       
        PatoResponseDTO response = patoService.cadastrarPatos(request);
        
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Pato Mãe", response.getNome());
        assertNotNull(response.getFilhos());
        assertTrue(response.getFilhos().isEmpty());

        verify(patoRepository, times(1)).save(any(Pato.class));
    }

    @Test
    @DisplayName("Deve cadastrar pato com 2 filhos de forma recursiva")
    void deveCadastrarPatoComFilhos() {
       
        PatoRequestDTO filho1 = PatoRequestDTO.builder().nome("Filho 1").filhos(null).build();
        PatoRequestDTO filho2 = PatoRequestDTO.builder().nome("Filho 2").filhos(null).build();

        PatoRequestDTO request = PatoRequestDTO.builder()
                .nome("Pato Mãe")
                .filhos(List.of(filho1, filho2))
                .build();

        when(patoRepository.save(any(Pato.class)))
                .thenAnswer(inv -> {
                    Pato p = inv.getArgument(0);
                    if (p.getNome().equals("Pato Mãe")) p.setId(10L);
                    if (p.getNome().equals("Filho 1")) p.setId(11L);
                    if (p.getNome().equals("Filho 2")) p.setId(12L);
                    return p;
                });

        PatoResponseDTO response = patoService.cadastrarPatos(request);

        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals(2, response.getFilhos().size());
        assertEquals("Filho 1", response.getFilhos().get(0).getNome());
        assertEquals("Filho 2", response.getFilhos().get(1).getNome());

        verify(patoRepository, times(3)).save(any());
    }
}
