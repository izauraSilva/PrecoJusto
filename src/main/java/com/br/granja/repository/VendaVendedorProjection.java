package com.br.granja.repository;

import java.time.LocalDateTime;

public interface VendaVendedorProjection {
    Long getVendaId();
    LocalDateTime getDataVenda();
    Double getValorTotalVenda();
    //String getDescricaoVenda();
    Long getVendedorId();
    String getNomeVendedor();
    String getCpfVendedor();
    String getMatriculaVendedor();
}
