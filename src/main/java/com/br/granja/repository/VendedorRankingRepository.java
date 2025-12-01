package com.br.granja.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.br.granja.domain.VendaPato;
import com.br.granja.domain.VendaPatoId;

public interface VendedorRankingRepository extends JpaRepository<VendaPato, VendaPatoId> {	

	String SQL_RANKING_VENDEDORES =
		    "SELECT " +
		    "    vd.cpf AS cpfVendedor, " +
		    "    vd.nome AS nomeVendedor, " +
		    "    vd.matricula AS matriculaVendedor, " +
		    "    COUNT(vagg.id) AS totalVendas, " +
		    "    COALESCE(SUM(vagg.total_venda), 0) AS valorTotalVendido " +
		    "FROM vendedor vd " +
		    "JOIN ( " +
		    "    SELECT " +
		    "        v.id, " +
		    "        v.vendedor_id, " +
		    "        v.valor_total AS total_venda " +
		    "    FROM venda v " +
		    "    WHERE v.data_venda BETWEEN :dataInicio AND :dataFim " +
		    "      AND EXISTS ( " +
		    "            SELECT 1 " +
		    "            FROM venda_patos vp2 " +
		    "            JOIN pato p2 ON vp2.pato_id = p2.id " +
		    "            WHERE vp2.venda_id = v.id " +
		    "      ) " +
		    ") vagg ON vagg.vendedor_id = vd.id " +
		    " GROUP BY vd.id, vd.cpf, vd.nome, vd.matricula " +
		    " ORDER BY " +
		    "  CASE WHEN :ordenacao = 'QUANTIDADE' THEN totalVendas END DESC, " +
		    "  CASE WHEN :ordenacao = 'VALOR' THEN valorTotalVendido END DESC;";		   
	

	    @Query(value = SQL_RANKING_VENDEDORES, nativeQuery = true)
	    List<VendedorRankingProjection> gerarRanking(
	        @Param("dataInicio") LocalDateTime dataInicio,
	        @Param("dataFim") LocalDateTime dataFim,
	        @Param("ordenacao") String ordenacao
	    );
}

	
