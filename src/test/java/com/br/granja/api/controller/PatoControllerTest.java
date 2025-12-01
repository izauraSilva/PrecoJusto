package com.br.granja.api.controller;

import com.br.granja.api.dto.PatoRequestDTO;
import com.br.granja.api.dto.PatoResponseDTO;
import com.br.granja.domain.Pato;
import com.br.granja.service.PatoService;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

@ExtendWith(MockitoExtension.class)
class PatoControllerTest {

    @Mock
    private PatoService patoService;

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void deveCadastrarPatoSemFilhosComStatus200() throws Exception {
        // Arrange
        PatoRequestDTO request = new PatoRequestDTO();
        request.setNome("Donald");
        request.setFilhos(null); // Sem filhos

        PatoResponseDTO responseMock = PatoResponseDTO.builder()
                .id(1L)
                .nome("Donald")
                .maeId(null)
                .filhos(null)
                .build();

        when(patoService.cadastrarPatos(org.mockito.Mockito.any()))
                .thenReturn(responseMock);

        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new PatoController(patoService)).build();

        // Act + Assert
        mockMvc.perform(post("/api/v1/patos")
                .contentType("application/json")
                .content(mapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Donald"))
                .andExpect(jsonPath("$.maeId").doesNotExist()); // é null, então não aparece no JSON
    }

    @Test
    void deveCadastrarPatoComFilhos() throws Exception {
        // Arrange
        PatoRequestDTO request = new PatoRequestDTO();
        request.setNome("Daisy");

        PatoResponseDTO responseMock = PatoResponseDTO.builder()
                .id(2L)
                .nome("Daisy")
                .maeId(null)
                .filhos(List.of(
                        PatoResponseDTO.builder()
                                .id(3L)
                                .nome("Patinho 1")
                                .maeId(2L)
                                .filhos(null)
                                .build()
                ))
                .build();

        when(patoService.cadastrarPatos(org.mockito.Mockito.any()))
                .thenReturn(responseMock);

        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new PatoController(patoService)).build();

        // Act + Assert
        mockMvc.perform(post("/api/v1/patos")
                .contentType("application/json")
                .content(mapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.nome").value("Daisy"))
                .andExpect(jsonPath("$.filhos[0].id").value(3))
                .andExpect(jsonPath("$.filhos[0].nome").value("Patinho 1"))
                .andExpect(jsonPath("$.filhos[0].maeId").value(2));
    }

    @Test
    void deveRetornar400QuandoNomeEmBranco() throws Exception {
        // Arrange
        PatoRequestDTO request = new PatoRequestDTO();
        request.setNome(""); // inválido

        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new PatoController(patoService)).build();

        // Act + Assert
        mockMvc.perform(post("/api/v1/patos")
                .contentType("application/json")
                .content(mapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
