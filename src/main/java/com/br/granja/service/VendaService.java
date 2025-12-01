package com.br.granja.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VendaService {

    private final ClienteRepository clienteRepo;
    private final VendedorRepository vendedorRepo;
    private final PatoRepository patoRepo;
    private final VendaRepository vendaRepo;
    
    private Double calcularPrecoVendaPato(Pato pato) {
    	
        long qtdFilhos = patoRepo.countByMae_Id(pato.getId());

        //COLOCAR NO PROPERTIES, NÃO DEIXAR FIXO NO CÓDIGO
        if (qtdFilhos == 1) return 50.0;
        if (qtdFilhos == 2) return 25.0;
        if (qtdFilhos == 0) return 70.0;

        //NO DOCUMENTO NÃO INFORMA PREÇO ACIMA DE 2 FILHOS
        throw new RegraNegocioException("O pato '"+pato.getNome()+"' tem "+qtdFilhos+
            " filhos, mas somente 0, 1 ou 2 são permitidos para precificação.");
    }
    
    @Transactional
    public VendaResponseDTO registrarVenda(VendaRequestDTO request) {

        Cliente cliente = clienteRepo.findById(request.getClienteId())
            .orElseThrow(() -> new RegraNegocioException("Cliente não encontrado"));

        Vendedor vendedor = vendedorRepo.findById(request.getVendedorId())
            .orElseThrow(() -> new RegraNegocioException("Vendedor não encontrado"));

        List<Pato> patos = request.getPatosIds().stream()
            .map(id -> patoRepo.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Pato não encontrado: " + id)))
            .collect(Collectors.toList());      
        
        patos.forEach(pato -> {
            if (Boolean.TRUE.equals(pato.getVendido())) {
                throw new RegraNegocioException("O pato '" + pato.getNome() + "' já foi vendido e não pode ser vendido novamente.");
            }
        });
     
        double total = patos.stream()
            .mapToDouble(this::calcularPrecoVendaPato)
            .sum();

        //COLOCAR NO PROPERTIES OS 20%, NÃO DEIXAR FIXO NO CÓDIGO
        if (Boolean.TRUE.equals(cliente.isElegivelDesconto())) {
            total *= 0.8; // aplica 20%
        }

        Venda venda = Venda.builder()
            .cliente(cliente)
            .vendedor(vendedor)
            .patos(patos)
            .valorTotal(total)
            .dataVenda(LocalDateTime.now())
            .build();

        vendaRepo.save(venda);

        patos.forEach(Pato::marcarVendido);
        patoRepo.saveAll(patos);

        return VendaResponseDTO.builder()
            .vendaId(venda.getId())
            .cliente(cliente.getNome())
            .vendedor(vendedor.getNome())
            .patos(patos.stream().map(Pato::getNome).collect(Collectors.toUnmodifiableList()))
            .dataVenda(venda.getDataVenda())
            .build();
    }	
	

}

