package com.br.granja.repository;

import java.time.LocalDateTime;

public interface VendaPatoRelatorioProjection {
    Long getVendaId();
    Long getPatoId();
    String getNomePato();
    //Double getPrecoPato();
    LocalDateTime getDataVenda();
    //String getDescricaoVenda();

    // Cliente
    String getNomeCliente();
    //String getCpfCliente();
    //Boolean getClienteDesconto();

    // Vendedor
    String getNomeVendedor();
    String getCpfVendedor();
    String getMatriculaVendedor();

    // Totais
    //Double getTotalVenda();
}
