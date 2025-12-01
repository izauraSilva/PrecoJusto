package com.br.granja.api.controller;

import com.br.granja.api.dto.ClienteRequestDTO;
import com.br.granja.api.dto.ClienteResponseDTO;
import com.br.granja.service.ClienteService;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import java.time.Instant;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ClienteControllerTest {

    private final ClienteService clienteService = Mockito.mock(ClienteService.class);
    private final ClienteController clienteController = new ClienteController(clienteService);
    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(clienteController).build();
    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void deveCadastrarClienteComSucesso() throws Exception {
        ClienteRequestDTO request = new ClienteRequestDTO("Iza Silva", true);
        ClienteResponseDTO response = new ClienteResponseDTO(1L, "Iza Silva", true);

        when(clienteService.cadastrarCliente(Mockito.any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/clientes")
                .contentType("application/json")
                .content(mapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Iza Silva"))
                .andExpect(jsonPath("$.elegivelDesconto").value(true));
    }

    @Test
    void deveRetornarClienteQuandoIdExistir() throws Exception {
        ClienteResponseDTO response = new ClienteResponseDTO(10L, "Cliente Teste", false);
        when(clienteService.buscarPorId(10L)).thenReturn(response);

        mockMvc.perform(get("/api/v1/clientes/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.nome").value("Cliente Teste"))
                .andExpect(jsonPath("$.elegivelDesconto").value(false));
    }

    //@Test
    void deveRetornar404QuandoClienteNaoExistir() throws Exception {
        when(clienteService.buscarPorId(50L))
            .thenThrow(new com.br.granja.exception.NotFoundException("Cliente não encontrado"));

        mockMvc.perform(get("/api/v1/clientes/50"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.nome").doesNotExist()); // opcional
    }
}
