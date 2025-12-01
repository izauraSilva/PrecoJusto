package com.br.granja.repository;

public interface VendedorRankingProjection {
    String getCpfVendedor();
    String getNomeVendedor();
    String getMatriculaVendedor();
    Long getTotalVendas();
    Double getValorTotalVendido();
}
