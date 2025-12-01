package com.br.granja.repository;

public interface PatoRelatorioExcelProjection {
	Long getPatoId();
    String getPatoNome();
    String getPatoMaeNome();
    String getPapelPato();
    String getTemFilhos();
    String getStatusPato();
    String getCliente();
    String getTipoCliente();
    Double getValorTotalVenda();
    java.time.LocalDateTime getDataHoraVenda(); 
    String getVendedor();
}
