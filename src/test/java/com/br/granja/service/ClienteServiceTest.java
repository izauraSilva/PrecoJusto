package com.br.granja.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.br.granja.api.dto.ClienteRequestDTO;
import com.br.granja.api.dto.ClienteResponseDTO;
import com.br.granja.domain.Cliente;
import com.br.granja.exception.ConflictException;
import com.br.granja.exception.NotFoundException;
import com.br.granja.repository.ClienteRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes da camada de Service do Cliente")
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private ClienteService clienteService;

    @Nested
    @DisplayName("Testes do método cadastrarCliente")
    class CadastrarClienteTest {

        @Test
        @DisplayName("Deve cadastrar cliente quando nome não existir")
        void deveCadastrarClienteComSucesso() {
            
            ClienteRequestDTO request = ClienteRequestDTO.builder()
                    .nome("Iza Silva")
                    .elegivelDesconto(true)
                    .build();

            Cliente clienteMock = Cliente.builder()
                    .id(1L)
                    .nome("Iza Silva")
                    .elegivelDesconto(true)
                    .build();

            when(clienteRepository.findByNomeIgnoreCase("Iza Silva")).thenReturn(Optional.empty());
            when(clienteRepository.save(any(Cliente.class))).thenReturn(clienteMock);

            // when
            ClienteResponseDTO response = clienteService.cadastrarCliente(request);

            // then
            assertNotNull(response);
            assertEquals(1L, response.getId());
            assertEquals("Iza Silva", response.getNome());
            assertTrue(response.isElegivelDesconto());

            verify(clienteRepository, times(1)).findByNomeIgnoreCase("Iza Silva");
            verify(clienteRepository, times(1)).save(any(Cliente.class));
        }

        @Test
        @DisplayName("Deve lançar exceção quando cliente com mesmo nome já existir")
        void deveLancarConflictExceptionQuandoNomeExistir() {
           
            ClienteRequestDTO request = ClienteRequestDTO.builder()
                    .nome("Iza Silva")
                    .elegivelDesconto(false)
                    .build();

            Cliente clienteExistente = Cliente.builder()
                    .id(2L)
                    .nome("Iza Silva")
                    .elegivelDesconto(false)
                    .build();

            when(clienteRepository.findByNomeIgnoreCase("Iza Silva"))
                    .thenReturn(Optional.of(clienteExistente));
            
            ConflictException ex = assertThrows(ConflictException.class,
                    () -> clienteService.cadastrarCliente(request));

            assertEquals("Cliente com nome 'Iza Silva' já existe.", ex.getMessage());
            verify(clienteRepository, times(1)).findByNomeIgnoreCase("Iza Silva");
            verify(clienteRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Testes do método buscarPorId")
    class BuscarPorIdTest {

        @Test
        @DisplayName("Deve retornar cliente quando existir o ID")
        void deveRetornarClienteQuandoIdExistir() {
            
            Cliente clienteMock = Cliente.builder()
                    .id(10L)
                    .nome("Maria")
                    .elegivelDesconto(true)
                    .build();

            when(clienteRepository.findById(10L)).thenReturn(Optional.of(clienteMock));
            
            ClienteResponseDTO response = clienteService.buscarPorId(10L);
           
            assertNotNull(response);
            assertEquals(10L, response.getId());
            assertEquals("Maria", response.getNome());
            assertTrue(response.isElegivelDesconto());
            verify(clienteRepository, times(1)).findById(10L);
        }

        @Test
        @DisplayName("Deve lançar exceção NotFound quando ID não existir")
        void deveLancarNotFoundExceptionQuandoIdNaoExistir() {
            
            when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

            NotFoundException ex = assertThrows(NotFoundException.class,
                    () -> clienteService.buscarPorId(99L));

            assertEquals("Cliente com ID 99 não encontrado.", ex.getMessage());
            verify(clienteRepository, times(1)).findById(99L);
        }
    }
}
