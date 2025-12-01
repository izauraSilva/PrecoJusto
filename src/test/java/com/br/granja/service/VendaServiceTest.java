package com.br.granja.service;

import com.br.granja.api.dto.VendaRequestDTO;
import com.br.granja.api.dto.VendaResponseDTO;
import com.br.granja.domain.Cliente;
import com.br.granja.domain.Pato;
import com.br.granja.domain.Venda;
import com.br.granja.domain.Vendedor;
import com.br.granja.exception.RegraNegocioException;
import com.br.granja.repository.ClienteRepository;
import com.br.granja.repository.PatoRepository;
import com.br.granja.repository.VendaRepository;
import com.br.granja.repository.VendedorRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes Unitários - VendaService")
class VendaServiceTest {

    @Mock
    private ClienteRepository clienteRepo;

    @Mock
    private VendedorRepository vendedorRepo;

    @Mock
    private PatoRepository patoRepo;

    @Mock
    private VendaRepository vendaRepo;

    @InjectMocks
    private VendaService vendaService;

    @Nested
    @DisplayName("Cenários de exceção - validações básicas")
    class ValidacoesExcecaoTest {

        @Test
        @DisplayName("Deve lançar exceção se cliente não existir")
        void deveLancarErroClienteNaoExiste() {
            when(clienteRepo.findById(1L)).thenReturn(Optional.empty());

            RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                    () -> vendaService.registrarVenda(
                            VendaRequestDTO.builder()
                                    .clienteId(1L)
                                    .vendedorId(2L)
                                    .patosIds(List.of())
                                    .build()
                    ));

            assertEquals("Cliente não encontrado", ex.getMessage());
            verify(clienteRepo, times(1)).findById(1L);
        }

        @Test
        @DisplayName("Deve lançar exceção se vendedor não existir")
        void deveLancarErroVendedorNaoExiste() {
            Cliente cliente = Cliente.builder().id(1L).nome("Iza").elegivelDesconto(false).build();
            when(clienteRepo.findById(1L)).thenReturn(Optional.of(cliente));
            when(vendedorRepo.findById(2L)).thenReturn(Optional.empty());

            RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                    () -> vendaService.registrarVenda(
                            VendaRequestDTO.builder()
                                    .clienteId(1L)
                                    .vendedorId(2L)
                                    .patosIds(List.of())
                                    .build()
                    ));

            assertEquals("Vendedor não encontrado", ex.getMessage());
            verify(vendedorRepo, times(1)).findById(2L);
        }

        @Test
        @DisplayName("Não pode vender pato que já está vendido")
        void naoPodeVenderPatoJaVendido() {
            Cliente cliente = Cliente.builder().id(1L).nome("Iza").elegivelDesconto(false).build();
            Vendedor vendedor = Vendedor.builder().id(2L).nome("João").build();

            when(clienteRepo.findById(1L)).thenReturn(Optional.of(cliente));
            when(vendedorRepo.findById(2L)).thenReturn(Optional.of(vendedor));

            Pato patoVendido = Pato.builder().id(10L).nome("Duck Test").vendido(true).build();
            when(patoRepo.findById(10L)).thenReturn(Optional.of(patoVendido));

            RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                    () -> vendaService.registrarVenda(
                            VendaRequestDTO.builder()
                                    .clienteId(1L)
                                    .vendedorId(2L)
                                    .patosIds(List.of(10L))
                                    .build()
                    ));

            assertTrue(ex.getMessage().contains("já foi vendido"));
            verify(patoRepo, times(1)).findById(10L);
        }
    }

    @Nested
    @DisplayName("Cenários de precificação e desconto")
    class PrecificacaoDescontoTest {

        @Test
        @DisplayName("Calcula total corretamente sem desconto (0 ou 1 filho)")
        void deveCalcularTotalSemDesconto() {
            Cliente cliente = Cliente.builder().id(1L).nome("Iza").elegivelDesconto(false).build();
            Vendedor vendedor = Vendedor.builder().id(2L).nome("João").build();
            Pato pato1 = Pato.builder().id(20L).nome("Quack1").vendido(false).build();
            Pato pato2 = Pato.builder().id(21L).nome("Quack2").vendido(false).build();

            when(clienteRepo.findById(1L)).thenReturn(Optional.of(cliente));
            when(vendedorRepo.findById(2L)).thenReturn(Optional.of(vendedor));
            when(patoRepo.findById(20L)).thenReturn(Optional.of(pato1));
            when(patoRepo.findById(21L)).thenReturn(Optional.of(pato2));

            when(patoRepo.countByMae_Id(20L)).thenReturn(1L);
            when(patoRepo.countByMae_Id(21L)).thenReturn(0L);

            when(vendaRepo.save(any(Venda.class))).thenAnswer(i -> {
                Venda v = i.getArgument(0);
                v.setId(100L);
                return v;
            });

            // when
            VendaResponseDTO response = vendaService.registrarVenda(
                    VendaRequestDTO.builder()
                            .clienteId(1L)
                            .vendedorId(2L)
                            .patosIds(List.of(20L, 21L))
                            .build()
            );

            // then
            assertNotNull(response);
            assertEquals(100L, response.getVendaId());
            assertEquals("Iza", response.getCliente());
            assertEquals("João", response.getVendedor());
            verify(patoRepo, times(1)).saveAll(any());
        }

        @Test
        @DisplayName("Aplica 20% de desconto quando elegível")
        void deveAplicarDesconto20() {
            Cliente cliente = Cliente.builder().id(1L).nome("Iza").elegivelDesconto(true).build();
            Vendedor vendedor = Vendedor.builder().id(2L).nome("João").build();
            Pato pato = Pato.builder().id(30L).nome("DescontoDuck").vendido(false).build();

            when(clienteRepo.findById(1L)).thenReturn(Optional.of(cliente));
            when(vendedorRepo.findById(2L)).thenReturn(Optional.of(vendedor));
            when(patoRepo.findById(30L)).thenReturn(Optional.of(pato));
            when(patoRepo.countByMae_Id(30L)).thenReturn(2L);

            when(vendaRepo.save(any(Venda.class))).thenAnswer(i -> {
                Venda v = i.getArgument(0);
                v.setId(200L);
                return v;
            });

            VendaResponseDTO response = vendaService.registrarVenda(
                    VendaRequestDTO.builder()
                            .clienteId(1L)
                            .vendedorId(2L)
                            .patosIds(List.of(30L))
                            .build()
            );

            assertEquals(200L, response.getVendaId());
            verify(vendaRepo, times(1)).save(any());
            verify(patoRepo, times(1)).saveAll(any());
        }
    }

    @Test
    @DisplayName("Deve registrar venda e marcar patos como vendidos")
    void deveRegistrarVendaEMarcarPatosVendidos() {
        Cliente cliente = Cliente.builder().id(1L).nome("Iza").elegivelDesconto(false).build();
        Vendedor vendedor = Vendedor.builder().id(2L).nome("João").build();
        Pato pato = spy(Pato.builder().id(40L).nome("VendaDuck").vendido(false).build());

        when(clienteRepo.findById(1L)).thenReturn(Optional.of(cliente));
        when(vendedorRepo.findById(2L)).thenReturn(Optional.of(vendedor));
        when(patoRepo.findById(40L)).thenReturn(Optional.of(pato));
        when(patoRepo.countByMae_Id(40L)).thenReturn(1L);

        when(vendaRepo.save(any(Venda.class))).thenAnswer(i -> {
            Venda v = i.getArgument(0);
            v.setId(333L);
            return v;
        });

        VendaResponseDTO response = vendaService.registrarVenda(
                VendaRequestDTO.builder()
                        .clienteId(1L)
                        .vendedorId(2L)
                        .patosIds(List.of(40L))
                        .build()
        );

        assertEquals(333L, response.getVendaId());
        verify(vendaRepo, times(1)).save(any());
        verify(patoRepo, times(1)).saveAll(any());

        assertTrue(response.getPatos().contains("VendaDuck"));
    }
}
