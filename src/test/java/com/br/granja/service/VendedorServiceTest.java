package com.br.granja.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.br.granja.api.dto.VendedorRequestDTO;
import com.br.granja.api.dto.VendedorResponseDTO;
import com.br.granja.domain.Vendedor;
import com.br.granja.exception.BusinessException;
import com.br.granja.repository.VendaRepository;
import com.br.granja.repository.VendedorRepository;

@ExtendWith(MockitoExtension.class)
class VendedorServiceTest {

    @Mock
    private VendedorRepository vendedorRepository;

    @Mock
    private VendaRepository vendaRepository;

    @InjectMocks
    private VendedorService vendedorService;

    private Vendedor vendedorMock;

    @BeforeEach
    void setup() {
        vendedorMock = new Vendedor();
        vendedorMock.setId(1L);
        vendedorMock.setCpf("12345678900");
        vendedorMock.setNome("Iza Trader");
        vendedorMock.setMatricula("MAT123");
        vendedorMock.setCriadoEm(Instant.now());
    }

    @Test
    void deveCriarVendedorComCpfNormalizado() {
        // Arrange
        var request = new VendedorRequestDTO("123.456.789-00", "Iza Trader", "MAT123");

        when(vendedorRepository.existsByCpf("12345678900")).thenReturn(false);
        when(vendedorRepository.existsByMatricula("MAT123")).thenReturn(false);
        when(vendedorRepository.save(any(Vendedor.class))).thenReturn(vendedorMock);

        // Act
        VendedorResponseDTO response = vendedorService.criar(request);

        // Assert
        assertEquals("12345678900", response.getCpf());
        assertEquals("Iza Trader", response.getNome());
        verify(vendedorRepository).save(any(Vendedor.class));
    }

    @Test
    void deveLancarErroQuandoCpfDuplicadoNaCriacao() {
        // Arrange
        var request = new VendedorRequestDTO("123.456.789-00", "Fulano", "MAT999");
        when(vendedorRepository.existsByCpf("12345678900")).thenReturn(true);

        // Act & Assert
        assertThrows(BusinessException.class, () -> vendedorService.criar(request));
        verify(vendedorRepository, never()).save(any());
    }

    @Test
    void deveBuscarVendedorPorId() {
        // Arrange
        when(vendedorRepository.findById(1L)).thenReturn(Optional.of(vendedorMock));

        // Act
        var response = vendedorService.buscarPorId(1L);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("12345678900", response.getCpf());
    }

    @Test
    void deveLancarErroAoBuscarVendedorInexistente() {
        // Arrange
        when(vendedorRepository.findById(2L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(BusinessException.class, () -> vendedorService.buscarPorId(2L));
    }

    @Test
    void deveListarTodosVendedores() {
        // Arrange
        when(vendedorRepository.findAll()).thenReturn(List.of(vendedorMock));

        // Act
        List<VendedorResponseDTO> lista = vendedorService.listarTodos();

        // Assert
        assertEquals(1, lista.size());
        assertEquals("Iza Trader", lista.get(0).getNome());
    }

    @Test
    void deveAtualizarVendedorComSucesso() {
        // Arrange
        var request = new VendedorRequestDTO("987.654.321-00", "Iza Atualizada", "MAT123");

        when(vendedorRepository.findById(1L)).thenReturn(Optional.of(vendedorMock));
        when(vendedorRepository.existsByCpf("98765432100")).thenReturn(false);
        when(vendedorRepository.save(any())).thenReturn(vendedorMock);

        // Act
        var response = vendedorService.atualizar(1L, request);

        // Assert
        assertEquals("98765432100", response.getCpf());
        assertEquals("Iza Atualizada", response.getNome());
    }

    @Test
    void deveLancarErroAoAtualizarCpfDuplicado() {
        // Arrange
        var request = new VendedorRequestDTO("987.654.321-00", "Nome", "MAT123");

        when(vendedorRepository.findById(1L)).thenReturn(Optional.of(vendedorMock));
        when(vendedorRepository.existsByCpf("98765432100")).thenReturn(true);

        // Act & Assert
        assertThrows(BusinessException.class, () -> vendedorService.atualizar(1L, request));
        verify(vendedorRepository, never()).deleteById(any());
    }

    @Test
    void deveExcluirVendedorComSucessoQuandoNaoTemVendas() {
        // Arrange
        when(vendedorRepository.existsById(1L)).thenReturn(true);
        when(vendaRepository.existsByVendedorId(1L)).thenReturn(false);

        // Act
        vendedorService.excluir(1L);

        // Assert
        verify(vendedorRepository).deleteById(1L);
    }

    @Test
    void deveLancarErroAoExcluirVendedorQueJaTemVendas() {
        // Arrange
        when(vendedorRepository.existsById(1L)).thenReturn(true);
        when(vendaRepository.existsByVendedorId(1L)).thenReturn(true);

        // Act & Assert
        assertThrows(BusinessException.class, () -> vendedorService.excluir(1L));
        verify(vendedorRepository, never()).deleteById(any());
    }

    @Test
    void deveLancarErroAoExcluirVendedorInexistente() {
        // Arrange
        when(vendedorRepository.existsById(99L)).thenReturn(false);

        // Act & Assert
        assertThrows(BusinessException.class, () -> vendedorService.excluir(99L));
    }
}
