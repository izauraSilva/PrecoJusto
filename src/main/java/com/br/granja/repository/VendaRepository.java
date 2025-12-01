package com.br.granja.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.br.granja.domain.Venda;

public interface VendaRepository extends JpaRepository<Venda, Long> {
	
	boolean existsByVendedorId(Long vendedorId);	
	
	String JPQL_LISTAR_VENDAS_POR_VENDEDOR = 
	        "SELECT v.id AS vendaId, " +
	        "       v.dataVenda AS dataVenda, " +
	        "       v.valorTotal AS valorTotalVenda, " +	      
	        "       vd.id AS vendedorId, " +
	        "       vd.nome AS nomeVendedor, " +
	        "       vd.cpf AS cpfVendedor, " +
	        "       vd.matricula AS matriculaVendedor " +
	        "FROM Venda v " +
	        "JOIN v.vendedor vd " +
	        "WHERE (:vendedorId IS NULL OR vd.id = :vendedorId) " +
	        "ORDER BY v.dataVenda DESC";

	    @Query(value = JPQL_LISTAR_VENDAS_POR_VENDEDOR)
	    List<VendaVendedorProjection> listarVendasPorVendedor(@Param("vendedorId") Long vendedorId);	    
	 	        
}
