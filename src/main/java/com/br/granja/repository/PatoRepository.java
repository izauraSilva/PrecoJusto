package com.br.granja.repository;


import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.br.granja.domain.Pato;

@Repository
public interface PatoRepository extends JpaRepository<Pato, Long> {
	
	long countByMae_Id(Long id);
	
	boolean existsByIdAndVendidoTrue(Long id);	
	
	@Query("SELECT " +
		       "p.id AS patoId, " +
		       "p.nome AS patoNome, " +
		       "pm.nome AS patoMaeNome, " +
		       "CASE WHEN p.mae IS NULL THEN 'mae' ELSE 'filho' END AS papelPato, " +
		       "CASE WHEN (SELECT COUNT(f) FROM Pato f WHERE f.mae = p) > 0 THEN 'sim' ELSE 'nao' END AS temFilhos, " +
		       "CASE WHEN p.vendido = true THEN 'vendido' ELSE 'disponível' END AS statusPato, " +
		       "c.nome AS cliente, " +
		       "CASE WHEN c.elegivelDesconto = true THEN 'com desconto' ELSE 'sem desconto' END AS tipoCliente, " +
		       "v.valorTotal AS valorTotalVenda, " +
		       "v.dataVenda AS dataHoraVenda, " +
		       "vd.nome AS vendedor " +
		       "FROM Pato p " +
		       "LEFT JOIN p.mae pm " +
		       "LEFT JOIN p.filhos f " +
		       "LEFT JOIN com.br.granja.domain.VendaPato vp ON vp.pato = p " +
		       "LEFT JOIN vp.venda v " +
		       "LEFT JOIN v.cliente c " +
		       "LEFT JOIN v.vendedor vd " +
		       "WHERE (:dataInicio IS NULL OR v.dataVenda >= :dataInicio) " +
		       "AND (:dataFim IS NULL OR v.dataVenda <= :dataFim)")
		List<PatoRelatorioExcelProjection> gerarRelatorioExcelComPeriodo(
		        @Param("dataInicio") LocalDateTime dataInicio,
		        @Param("dataFim") LocalDateTime dataFim
		);
		        
}
