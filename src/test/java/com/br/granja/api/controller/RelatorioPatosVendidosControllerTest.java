package com.br.granja.api.controller;

import com.br.granja.repository.VendaPatoRelatorioProjection;
import com.br.granja.repository.VendaPatoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@ExtendWith(MockitoExtension.class)
class RelatorioPatosVendidosControllerTest {

    @Mock
    private VendaPatoRepository vendaPatoRepository;

    @Test
    void deveRetornarRelatorioComStatus200() throws Exception {
        // Arrange (Mock apenas com métodos existentes na interface)
        VendaPatoRelatorioProjection projection1 = new VendaPatoRelatorioProjection() {
            @Override public Long getVendaId() { return 1L; }
            @Override public Long getPatoId() { return 10L; }
            @Override public String getNomePato() { return "Donald"; }
            @Override public LocalDateTime getDataVenda() { return LocalDateTime.of(2025, 4, 1, 10, 0); }
            @Override public String getNomeCliente() { return "Maria"; }
            @Override public String getNomeVendedor() { return "Iza"; }
            @Override public String getCpfVendedor() { return "12345678900"; }
            @Override public String getMatriculaVendedor() { return "MAT001"; }
        };

        VendaPatoRelatorioProjection projection2 = new VendaPatoRelatorioProjection() {
            @Override public Long getVendaId() { return 2L; }
            @Override public Long getPatoId() { return 20L; }
            @Override public String getNomePato() { return "Daisy"; }
            @Override public LocalDateTime getDataVenda() { return LocalDateTime.of(2025, 4, 2, 11, 30); }
            @Override public String getNomeCliente() { return "João"; }
            @Override public String getNomeVendedor() { return "Iza"; }
            @Override public String getCpfVendedor() { return "12345678900"; }
            @Override public String getMatriculaVendedor() { return "MAT002"; }
        };

        when(vendaPatoRepository.gerarRelatorio()).thenReturn(List.of(projection1, projection2));

        var controller = new RelatorioPatosVendidosController(vendaPatoRepository);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller).build();

        // Act + Assert
        mockMvc.perform(get("/api/v1/relatorios/patos-vendidos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].vendaId").value(1))
                .andExpect(jsonPath("$[0].nomePato").value("Donald"))
                .andExpect(jsonPath("$[0].nomeCliente").value("Maria"))
                .andExpect(jsonPath("$[0].nomeVendedor").value("Iza"))
                .andExpect(jsonPath("$[1].vendaId").value(2))
                .andExpect(jsonPath("$[1].nomePato").value("Daisy"))
                .andExpect(jsonPath("$[1].nomeCliente").value("João"))
                .andExpect(jsonPath("$[1].nomeVendedor").value("Iza"));
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoHouverRegistros() throws Exception {
        // Arrange
        when(vendaPatoRepository.gerarRelatorio()).thenReturn(List.of());

        var controller = new RelatorioPatosVendidosController(vendaPatoRepository);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller).build();

        // Act + Assert
        mockMvc.perform(get("/api/v1/relatorios/patos-vendidos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
