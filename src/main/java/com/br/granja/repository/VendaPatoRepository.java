package com.br.granja.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.br.granja.domain.VendaPato;
import com.br.granja.domain.VendaPatoId;

public interface VendaPatoRepository extends JpaRepository<VendaPato, VendaPatoId> {

	String QUERY_RELATORIO =
	        "SELECT v.venda.id           AS vendaId, " +
	        "v.pato.id                  AS patoId, " +
	        "v.pato.nome                AS nomePato, " +
	        //"v.pato.preco               AS precoPato, " +
	        "v.venda.dataVenda          AS dataVenda, " +
	        "" +
	        // Cliente
	        "v.venda.cliente.nome       AS nomeCliente, " +	
	        "" +
	        // Vendedor
	        "v.venda.vendedor.nome      AS nomeVendedor, " +
	        "v.venda.vendedor.cpf       AS cpfVendedor, " +
	        "v.venda.vendedor.matricula AS matriculaVendedor, " +
	        "" +
	        // Total da venda
	        "v.venda.valorTotal         AS totalVenda " +
	        "FROM VendaPato v " +
	        "ORDER BY v.venda.dataVenda DESC";

	    @Query(QUERY_RELATORIO)
	    List<VendaPatoRelatorioProjection> gerarRelatorio();
}

